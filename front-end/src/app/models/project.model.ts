import { Profile } from "./profile.model";

export interface Project {
    id : string,
    projectCode : string,
    projectName : string,
    pmId : string,
    status : string,
    description : string,
    startDate : string,
    employeeIds : string[]
}