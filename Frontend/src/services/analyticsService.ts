import apiClient from './api';
import { AnalyticsSummary, CategoryBreakdown, MonthlyTrend, ApiResponse } from '@/types';

export const analyticsService = {
  getDashboardSummary: async (startDate?: string, endDate?: string): Promise<AnalyticsSummary> => {
    const params = new URLSearchParams();
    if (startDate?.trim()) params.append('startDate', startDate.trim());
    if (endDate?.trim()) params.append('endDate', endDate.trim());

    const response = await apiClient.get<ApiResponse<AnalyticsSummary>>(
      `/analytics/dashboard?${params.toString()}`
    );
    return response.data.data;
  },

  getCategoryBreakdown: async (startDate?: string, endDate?: string): Promise<CategoryBreakdown[]> => {
    const params = new URLSearchParams();
    if (startDate?.trim()) params.append('startDate', startDate.trim());
    if (endDate?.trim()) params.append('endDate', endDate.trim());

    const response = await apiClient.get<ApiResponse<CategoryBreakdown[]>>(
      `/analytics/category-breakdown?${params.toString()}`
    );
    return response.data.data;
  },

  getMonthlyTrends: async (months = 6): Promise<MonthlyTrend[]> => {
    const safeMonths = Number.isFinite(months)
      ? Math.min(60, Math.max(1, Math.trunc(months)))
      : 6;
    const response = await apiClient.get<ApiResponse<MonthlyTrend[]>>(
      `/analytics/monthly-trends?months=${safeMonths}`
    );
    return response.data.data;
  },
};
