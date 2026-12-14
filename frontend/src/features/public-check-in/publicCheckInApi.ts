import{apiRequest}from'../../app/api/sessionClient';import type{VisitorQrSummary}from'../attendance/attendanceApi'
export const getCheckInInfo=(token:string)=>apiRequest<VisitorQrSummary>(`/public/check-ins/${token}`)
export const submitCheckIn=(token:string)=>apiRequest<{publicId:string;eventName:string;submittedAt:string;label:string}>(`/public/check-ins/${token}`,{method:'POST'})
