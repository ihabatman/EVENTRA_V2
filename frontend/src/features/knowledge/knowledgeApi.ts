import { apiRequest } from '../../app/api/sessionClient'
export type GuideChangeProposal={publicId:string;sourceReportId:string;proposedContent:string;reason:string;status:'SUBMITTED';createdByName:string;createdAt:string|null}
export type CreateGuideChangeProposal={sourceReportId:string;proposedContent:string;reason:string}
export const listGuideProposals=(eventId:string)=>apiRequest<GuideChangeProposal[]>(`/events/${eventId}/guide-change-proposals`)
export const createGuideProposal=(eventId:string,input:CreateGuideChangeProposal)=>apiRequest<GuideChangeProposal>(`/events/${eventId}/guide-change-proposals`,{method:'POST',body:JSON.stringify(input)})
