import { Profile } from "./profile.model";
import { WorkingLog } from "./workingLog.model";

export interface Work {
    id: string,
    code: string,
    type: number,
    workHours: number,
    workDate: string,
    reportDate: string,
    approveDate: string,
    projectId: string,
    performerId: string,
    performer: Profile,
    creatorId: string,
    creator: Profile,
    approverId: string,
    approver: Profile,
    status: string,
    description: string,
    projectName: string,
    workingLog: WorkingLog,
    pmIds: string[],
}