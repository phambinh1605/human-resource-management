import { Profile } from "./profile.model";

export interface Project {
    id : string,
    projectCode : string,
    projectName : string,
    pmIds: { [key: string]: { status: string, time: string, fullName: string } },
    status : string,
    description : string,
    startDate : string,
    employeeIds : string[],
    employeeNames : string[],
    managerNames : string[]
}