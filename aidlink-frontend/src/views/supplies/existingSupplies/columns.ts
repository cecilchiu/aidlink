import { h } from 'vue';
import { NAvatar, NTag } from 'naive-ui';
import { BasicColumn } from '@/components/Table';

export interface ListData {
  id: number;
  category: string;
  itemName: string;
  unit: string;
  currentStock: number;
  criticalStock: number;
  notes: string;
  createdAt: string;
  updatedAt: string;
}

const categoryMap = {
  MEDICAL_SUPPLIES: { label: '醫療用品', type: 'info' },
  DISASTER_TOOLS: { label: '救災工具', type: 'warning' },
  // Add more categories if needed
};

export const columns: BasicColumn<ListData>[] = [
  {
    title: 'ID',
    key: 'id',
    width: 80,
  },
  {
    title: '類別',
    key: 'category',
    width: 120,
    render(record) {
      const categoryInfo = categoryMap[record.category] || { label: record.category, type: 'default' };
      return h(
        NTag,
        {
          type: categoryInfo.type,
          bordered: false,
        },
        {
          default: () => categoryInfo.label,
        }
      );
    },
  },
  {
    title: '物品名稱',
    key: 'itemName',
    width: 150,
  },
  {
    title: '單位',
    key: 'unit',
    width: 80,
  },
  {
    title: '目前庫存',
    key: 'currentStock',
    width: 100,
  },
  {
    title: '警戒庫存',
    key: 'criticalStock',
    width: 100,
  },
  {
    title: '備註',
    key: 'notes',
    width: 200,
  },
];
