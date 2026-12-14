import { apiRequest } from '../../app/api/sessionClient'
export type TaskStatus='NOT_STARTED'|'IN_PROGRESS'|'BLOCKED'|'COMPLETED';export type TaskPriority='LOW'|'MEDIUM'|'HIGH'
export type Task={publicId:string;departmentId:string;departmentName:string;title:string;description:string;dueDate:string;priority:TaskPriority;status:TaskStatus;accountableAssigneeId:string;accountableAssigneeName:string;collaboratorIds:string[]}
export type CreateTask={title:string;description:string;dueDate:string;priority:TaskPriority;accountableAssigneeId:string;collaboratorIds:string[]}
export const listTasks=(eventId:string)=>apiRequest<Task[]>(`/events/${eventId}/tasks`)
export const createTask=(eventId:string,departmentId:string,input:CreateTask)=>apiRequest<Task>(`/events/${eventId}/tasks/departments/${departmentId}`,{method:'POST',body:JSON.stringify(input)})
export const changeStatus=(eventId:string,taskId:string,status:TaskStatus)=>apiRequest<Task>(`/events/${eventId}/tasks/${taskId}/status`,{method:'PATCH',body:JSON.stringify({status})})
