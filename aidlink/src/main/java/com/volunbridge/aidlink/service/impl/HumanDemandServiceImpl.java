package com.volunbridge.aidlink.service.impl;

import com.volunbridge.aidlink.dto.Coordinates;
import com.volunbridge.aidlink.dto.response.HumanResourceDemandResponse;
import com.volunbridge.aidlink.dto.VerifiedUserDataDto;
import com.volunbridge.aidlink.entity.HumanResourceDemand;
import com.volunbridge.aidlink.enums.DriverLicense;
import com.volunbridge.aidlink.enums.Language;
import com.volunbridge.aidlink.enums.ProfessionalLicense;
import com.volunbridge.aidlink.service.DemandService;
import com.volunbridge.aidlink.service.HumanDemandService;
import com.volunbridge.aidlink.service.Ipservice;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class HumanDemandServiceImpl implements HumanDemandService {

    private final DemandService demandService;
    private final Ipservice ipservice;

    @AllArgsConstructor
    private static class DemandScore {
        private final HumanResourceDemand demand;
        private final int score;
        private final String message;

        public HumanResourceDemand getDemand() {
            return demand;
        }

        public int getScore() {
            return score;
        }

        public String getMessage() {
            return message;
        }
    }

    @Override
    public HumanResourceDemandResponse getRecommendTask(VerifiedUserDataDto userDataDto, HttpServletRequest request) {

        Coordinates coords = ipservice.getCoordinatesFromRequest(request);
        List<HumanResourceDemand> demands = demandService.getCurrentlyActiveDemands();

        if (coords != null && !demands.isEmpty()) {
            List<HumanResourceDemand> distanceDemands = demandService.findByIdsOrderByDistance(coords.lat(), coords.lon());
            if (!distanceDemands.isEmpty()) {
                demands = distanceDemands;
            }
        }

        HumanResourceDemandResponse res = new HumanResourceDemandResponse();
        res.setUserPhone(userDataDto.contactPhone());
        res.setUserName(userDataDto.name());

        if (demands.isEmpty()) {
            res.setRecommendTask(new ArrayList<>());
            res.setMessage("目前沒有可推薦的任務。");
            return res;
        }

        List<DemandScore> scoredDemands = demands.stream().map(demand -> {
            StringBuilder messageBuilder = new StringBuilder();
            int score = calculateScore(demand, userDataDto, messageBuilder);
            return new DemandScore(demand, score, messageBuilder.toString());
        }).collect(Collectors.toList());

        List<DemandScore> recommendedDemands = scoredDemands.stream()
                .filter(ds -> ds.getScore() > 0)
                .sorted(Comparator.comparingInt(DemandScore::getScore).reversed()
                        .thenComparing(ds -> ds.getDemand().getStartTime()))
                .collect(Collectors.toList());

        if (recommendedDemands.isEmpty()) {
            res.setRecommendTask(demands.stream()
                    .sorted(Comparator.comparing(HumanResourceDemand::getStartTime))
                    .collect(Collectors.toList()));
            res.setMessage("符合基本條件的任務已按開始時間排序。");
        } else {
            // Return the full sorted list of demands
            res.setRecommendTask(recommendedDemands.stream()
                    .map(DemandScore::getDemand)
                    .collect(Collectors.toList()));
            
            // But the message should only be for the top-scoring one
            DemandScore bestDemand = recommendedDemands.get(0);
            String message = String.format("推薦任務： %s， %s", bestDemand.getDemand().getTitle(), bestDemand.getMessage());
            res.setMessage(message);
        }

        return res;
    }

    private int calculateScore(HumanResourceDemand demand, VerifiedUserDataDto userData, StringBuilder messageBuilder) {
        int score = 0;

        // 專業證照比對
        if (userData.professionalLicense() != null && !userData.professionalLicense().isEmpty() && demand.getProfessionalLicense() != null && !demand.getProfessionalLicense().isEmpty()) {
            List<String> userLicenseNames = Arrays.asList(userData.professionalLicense().split(","));
            List<String> demandLicenses = Arrays.asList(demand.getProfessionalLicense().split(","));

            List<String> matchedLicenses = userLicenseNames.stream()
                    .filter(name -> {
                        String code = String.valueOf(ProfessionalLicense.getCodeByName(name));
                        return demandLicenses.contains(code);
                    })
                    .collect(Collectors.toList());

            if (!matchedLicenses.isEmpty()) {
                score += 8;
                messageBuilder.append("具備專業證照: ").append(String.join(", ", matchedLicenses)).append("。 ");
            }
        }

        // 駕照比對
        if (userData.driverLicense() != null && !userData.driverLicense().isEmpty() && demand.getDriverLicense() != null && !demand.getDriverLicense().isEmpty()) {
            List<String> userLicenseNames = Arrays.asList(userData.driverLicense().split(","));
            List<String> demandLicenses = Arrays.asList(demand.getDriverLicense().split(","));

            List<String> matchedLicenses = userLicenseNames.stream()
                    .filter(name -> {
                        String code = String.valueOf(DriverLicense.getCodeByName(name));
                        return demandLicenses.contains(code);
                    })
                    .collect(Collectors.toList());

            if (!matchedLicenses.isEmpty()) {
                score += 4;
                messageBuilder.append("具備駕照: ").append(String.join(", ", matchedLicenses)).append("。 ");
            }
        }

        // 體力等級比對
        if (userData.effortLevel() != null && userData.effortLevel().equals(String.valueOf(demand.getEffortLevel()))) {
            score += 2;
            messageBuilder.append("體力等級符合。 ");
        }

        // 語言能力比對
        if (userData.language() != null && !userData.language().isEmpty() && demand.getLanguage() != null && !demand.getLanguage().isEmpty()) {
            List<String> userLanguageNames = Arrays.asList(userData.language().split(","));
            List<String> demandLanguages = Arrays.asList(demand.getLanguage().split(","));

            List<String> matchedLanguages = userLanguageNames.stream()
                    .filter(name -> {
                        String code = String.valueOf(Language.getCodeByName(name));
                        return demandLanguages.contains(code);
                    })
                    .collect(Collectors.toList());

            if (!matchedLanguages.isEmpty()) {
                score += 1;
                messageBuilder.append("語言能力: ").append(String.join(", ", matchedLanguages)).append("。 ");
            }
        }

        return score;
    }
}
