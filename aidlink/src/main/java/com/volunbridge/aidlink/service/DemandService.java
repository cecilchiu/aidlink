
package com.volunbridge.aidlink.service;

import com.volunbridge.aidlink.dto.*;
import com.volunbridge.aidlink.dto.Request.CreateDemandRequest;
import com.volunbridge.aidlink.dto.response.BoardStatusDemandTaskResponse;
import com.volunbridge.aidlink.dto.response.HumanResourceDemandResponse;
import com.volunbridge.aidlink.entity.HumanResourceDemand;
import com.volunbridge.aidlink.entity.VerifiedUserProfile;
import com.volunbridge.aidlink.entity.VolunteerTaskParticipation;
import com.volunbridge.aidlink.enums.RecordStatus;
import com.volunbridge.aidlink.enums.TaskStatus;
import com.volunbridge.aidlink.repository.HumanResourceDemandRepository;
import com.volunbridge.aidlink.repository.VerifiedUserProfileRepository;
import com.volunbridge.aidlink.repository.VolunteerTaskParticipationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DemandService {

    private final HumanResourceDemandRepository humanResourceDemandRepository;
    private final VerifiedUserProfileRepository verifiedUserProfileRepository;
    private final VolunteerTaskParticipationRepository volunteerTaskParticipationRepository;
    private final MessageService messageService;

    public DemandService(HumanResourceDemandRepository humanResourceDemandRepository, VerifiedUserProfileRepository verifiedUserProfileRepository, VolunteerTaskParticipationRepository volunteerTaskParticipationRepository, MessageService messageService) {
        this.humanResourceDemandRepository = humanResourceDemandRepository;
        this.verifiedUserProfileRepository = verifiedUserProfileRepository;
        this.volunteerTaskParticipationRepository = volunteerTaskParticipationRepository;
        this.messageService = messageService;
    }

    @Transactional
    public HumanResourceDemand updateDemandStatus(Long id, TaskStatus newStatus) {
        // 1. 根據 id 尋找對應的任務，如果找不到，拋出異常
        HumanResourceDemand demand = humanResourceDemandRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("找不到 ID 為 " + id + " 的人力需求"));

        // 2. 更新狀態
        demand.setStatus(newStatus);
        if (newStatus.equals(TaskStatus.OPEN) || newStatus.equals(TaskStatus.CANCELLED)) {
            String status = newStatus.equals(TaskStatus.OPEN) ? "已啟用" : "已取消";
            messageService.sendStatusEmail(demand.getContactPerson(), demand.getContactPhone(), status, demand.getTitle());
        }
        return humanResourceDemandRepository.save(demand);
    }

    public List<HumanResourceDemand> findDemandsByStatuses(Set<TaskStatus> statuses) {
        if (statuses == null || statuses.isEmpty()) {
            return humanResourceDemandRepository.findAll();
        }
        return humanResourceDemandRepository.findByStatusIn(statuses);
    }

    @Transactional
    public HumanResourceDemand createDemand(CreateDemandRequest request) {
        //todo 增加欄位
        HumanResourceDemand newDemand = new HumanResourceDemand();
        newDemand.setTitle(request.title());
        newDemand.setDescription(request.description());
        newDemand.setAddress(request.address());
        newDemand.setLongitude(request.longitude());
        newDemand.setLatitude(request.latitude());
        newDemand.setCategory(request.category());
        newDemand.setPeopleNeeded(request.peopleNeeded());
        newDemand.setCurrentPeople(0);
        newDemand.setEffortLevel(request.effortLevel());
        newDemand.setSkills(request.skills());
        newDemand.setStartTime(request.startTime());
        newDemand.setEndTime(request.endTime());
        newDemand.setContactPerson(request.contactPerson());
        newDemand.setContactPhone(request.contactPhone());
        newDemand.setSiteSafe(request.isSiteSafe());
        newDemand.setSafetyNotes(request.safetyNotes());

        return humanResourceDemandRepository.save(newDemand);
    }

    public List<HumanResourceDemand> getCurrentlyActiveDemands() {
        // 1. 定義要查詢的有效狀態
        Collection<TaskStatus> activeStatuses = Arrays.asList(
                TaskStatus.OPEN,
                TaskStatus.IN_PROGRESS
        );
        LocalDateTime now = LocalDateTime.now();
        return humanResourceDemandRepository.findByStatusInAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(
                activeStatuses,
                now,
                now);
    }

    public HumanResourceDemand getDemandById(Long id) throws Exception {
        return humanResourceDemandRepository.findById(id)
                .orElse(null);
    }

    public List<DemandStatusSummaryDTO> getDemandStatusSummary() {
        return humanResourceDemandRepository.countDemandsByStatus().stream()
                .map(result -> new DemandStatusSummaryDTO((TaskStatus) result[0], (Long) result[1]))
                .collect(Collectors.toList());
    }

    @Transactional
    public boolean addDemandTaskPeople(Long taskId,String phone) throws Exception {
        Optional<HumanResourceDemand> task =
                humanResourceDemandRepository.findByIdAndStatusIn(taskId,Set.of(TaskStatus.OPEN, TaskStatus.IN_PROGRESS));
        Optional<VerifiedUserProfile> userData = verifiedUserProfileRepository.findByContactPhone(phone);

        if(task.isEmpty() || userData.isEmpty()){
            return false;
        }

        int currentPeople = task.get().getCurrentPeople() != null ? task.get().getCurrentPeople() : 0;
        int peopleNeeded = task.get().getPeopleNeeded();

        if (currentPeople + 1 > peopleNeeded) {
            return false;
        }

        task.get().setCurrentPeople(currentPeople + 1);

        VolunteerTaskParticipation record = new VolunteerTaskParticipation();
        record.setHumanResourceDemandId(task.get().getId());
        record.setVerifiedUserProfileId(userData.get().getId());
        record.setStatus(RecordStatus.ON_BOARD);
        volunteerTaskParticipationRepository.save(record);
        humanResourceDemandRepository.save(task.get());

        return true;
    }

    @Transactional
    public BoardStatusDemandTaskResponse offBoardDemandTask(String phone, boolean needDeleted) throws Exception {

        BoardStatusDemandTaskResponse res = new BoardStatusDemandTaskResponse();
        Optional<VerifiedUserProfile> userData = verifiedUserProfileRepository.findByContactPhone(phone);
        if (userData.isEmpty()) {
            return res;
        }

        Optional<VolunteerTaskParticipation> record =
                volunteerTaskParticipationRepository.findFirstByVerifiedUserProfileIdAndStatus(
                        userData.get().getId(), RecordStatus.ON_BOARD);
        if (record.isEmpty()) {
            res.setUser(userData.get());
            return res;
        }

        Optional<HumanResourceDemand> task =
                humanResourceDemandRepository.findById(record.get().getHumanResourceDemandId());
        if (task.isEmpty()) {
            res.setUser(userData.get());
            res.setRecord(record.get());
            return res;
        }

        res.setTask(task.get());
        res.setRecord(record.get());
        res.setUser(userData.get());

        if(needDeleted){
            int currentPeople = task.get().getCurrentPeople() != null ? task.get().getCurrentPeople() : 0;
            task.get().setCurrentPeople(Math.max(currentPeople - 1, 0));

            record.get().setStatus(RecordStatus.OFF_BOARD);
            record.get().setEndAt(LocalDateTime.now());

            volunteerTaskParticipationRepository.save(record.get());
            humanResourceDemandRepository.save(task.get());
        }

        return res;
    }

    public List<VerifiedUserDataDto> getTaskVolunteers(@RequestParam Long taskId , List<RecordStatus> status){
        List<VolunteerTaskParticipation> participations = volunteerTaskParticipationRepository.findByHumanResourceDemandIdAndStatusIn(taskId, status);
        if(participations.isEmpty()){
            return new ArrayList<>();
        }
        //todo 要寫成多個
       return participations.stream()
                .map(r -> verifiedUserProfileRepository.findById(r.getVerifiedUserProfileId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(user -> new VerifiedUserDataDto(
                        user.getName(),
                        user.getRocBirthday(),
                        user.getRegisteredAddress(),
                        user.getContactPhone(),
                        user.getBloodType(),
                        user.getNationalIdNo(),
                        user.getProfessionalLicense(),
                        user.getDriverLicense(),
                        user.getSpecialSkill(),
                        user.getEffortLevel(),
                        user.getLanguage(),
                        user.getEmergencyContact(),
                        user.getEmergencyContactPhone()
                ))
                .toList();
    }

    public List<HumanResourceDemand> findByIdsOrderByDistance(@Param("lat") double lat,
                                                              @Param("lng") double lng){
        LocalDateTime now = LocalDateTime.now();

        return humanResourceDemandRepository.findAllWithinDistance(lat,lng,now);
    }

    public HumanResourceDemandResponse findOnBoardTask(String phone) {
        HumanResourceDemandResponse res = new HumanResourceDemandResponse();
        res.setUserPhone(phone);
        res.setRecommendTask(Collections.emptyList());

        var userOpt = verifiedUserProfileRepository.findByContactPhone(phone);
        if (userOpt.isEmpty()) return res;

        var user = userOpt.get();
        res.setUserName(user.getName());

        var recordOpt = volunteerTaskParticipationRepository
                .findFirstByVerifiedUserProfileIdAndStatus(user.getId(), RecordStatus.ON_BOARD);
        if (recordOpt.isEmpty()) return res;

        var demandOpt = humanResourceDemandRepository.findById(recordOpt.get().getHumanResourceDemandId());
        if (demandOpt.isEmpty()) return res;

        res.setRecommendTask(List.of(demandOpt.get()));
        return res;
    }

}
