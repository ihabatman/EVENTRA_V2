import { apiRequest } from '../../app/api/sessionClient'
export type Department={publicId:string;name:string}
export type CommitteeMember={accountPublicId:string;displayName:string;role:'DEPARTMENT_LEADER'|'COMMITTEE_MEMBER'}
export const listDepartments=(eventId:string)=>apiRequest<Department[]>(`/events/${eventId}/departments`)
export const applyTemplate=(eventId:string)=>apiRequest<Department[]>(`/events/${eventId}/departments/default-template`,{method:'POST'})
export const createDepartment=(eventId:string,name:string)=>apiRequest<Department>(`/events/${eventId}/departments`,{method:'POST',body:JSON.stringify({name})})
export const removeDepartment=(eventId:string,departmentId:string)=>apiRequest<void>(`/events/${eventId}/departments/${departmentId}`,{method:'DELETE'})
export const listMembers=(eventId:string,departmentId:string)=>apiRequest<CommitteeMember[]>(`/events/${eventId}/departments/${departmentId}/members`)
export const appointLeader=(eventId:string,departmentId:string,accountId:string)=>apiRequest<CommitteeMember>(`/events/${eventId}/departments/${departmentId}/leaders`,{method:'POST',body:JSON.stringify({accountId})})
export const assignMember=(eventId:string,departmentId:string,accountId:string)=>apiRequest<CommitteeMember>(`/events/${eventId}/departments/${departmentId}/members`,{method:'POST',body:JSON.stringify({accountId})})
