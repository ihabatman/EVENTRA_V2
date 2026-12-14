import { apiRequest } from '../../app/api/sessionClient'

export type TaskEvidence = { taskId: string; taskTitle: string; taskStatus: string }
export type DepartmentReport = {
  publicId: string; eventId: string; departmentId: string; departmentName: string; title: string
  summary: string; outcomes: string; challenges: string; recommendations: string
  createdByName: string; createdAt: string | null; taskEvidence: TaskEvidence[]
}
export type CreateDepartmentReport = {
  departmentId: string; title: string; summary: string; outcomes: string
  challenges: string; recommendations: string; taskIds: string[]
}
export const listReports = (eventId: string) => apiRequest<DepartmentReport[]>(`/events/${eventId}/reports`)
export const createReport = (eventId: string, input: CreateDepartmentReport) =>
  apiRequest<DepartmentReport>(`/events/${eventId}/reports`, { method: 'POST', body: JSON.stringify(input) })
