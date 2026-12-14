import{apiRequest}from'../../app/api/sessionClient'
export type VisitorQrSummary={publicId:string;eventName:string;opensAt:string;closesAt:string;status:'OPEN'|'REVOKED';submissionCount:number;label:string}
export type VisitorQrCreated={publicId:string;token:string;eventName:string;opensAt:string;closesAt:string}
export const listVisitorQrs=(eventId:string)=>apiRequest<VisitorQrSummary[]>(`/events/${eventId}/visitor-qr`)
export const createVisitorQr=(eventId:string,opensAt:string,closesAt:string)=>apiRequest<VisitorQrCreated>(`/events/${eventId}/visitor-qr`,{method:'POST',body:JSON.stringify({opensAt,closesAt})})
