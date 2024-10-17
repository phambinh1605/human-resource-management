import { Profile } from "./profile.model";

export interface Department {
    id: string;
    departmentName: string;
    parentDepartmentId: string;
    memberIds: string[];
    members: Profile[];
}