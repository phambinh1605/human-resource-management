import { TreeNode } from 'primeng/api';

export interface DepartmentTreeNode extends TreeNode {
    data: Department;
    children?: DepartmentTreeNode[];
}

export interface Department {
    id: string;
    departmentName: string;
    parentDepartment: Department;
    userIds: string[];
}