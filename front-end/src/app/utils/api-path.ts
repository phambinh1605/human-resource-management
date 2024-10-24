import { environment } from '../../environments/environment';

export const CONFIG = {
    GATEWAY : environment.GATEWAY,
}

export const API_PATH = {
    LOGIN : '/identity/auth/log-in',
    ADD_USER: '/identity/register',
    LOGOUT : '/identity/auth/logout',
    CHANGE_CREDENTIALS : '/identity/edit/',
    PROFILES : '/profile/profiles',
    PROFILE : '/profile/',
    EDIT_PROFILE : '/profile/edit',
    DEPARTMENTS : '/profile/departments',
    DEPARTMENT_DETAIL : '/profile/department',
    DELETE_DEPARTMENT : '/profile/department/',
    ADD_DEPARTMENT : '/profile/department',
    FILTER_PROFILES : '/filter',
    ADD_PROJECT : '/project/new-project',
    PROJECTS : '/project/projects',
    DELETE_PROJECT : '/project/delete',
    PROJECT_DETAIL : '/project/',
    PROJECT_DETAILS_BY_MEMBER_ID : '/project/member/',
    EDIT_PROJECT : '/project/edit/',
    FILTER_PROJECT: '/project/filter',
    WORK_LIST : '/work/page',
    ADD_WORK : '/work/',
    DELETE_WORK_LIST : '/work/delete-list',
    APPROVE_WORK_LIST : '/work/update-list',
    PROJECT_WORKING_HISTORY : '/work/work-project/',
    WORK_DETAIL : '/work/',
    UPDATE_WORK_BY_ID : '/work/',
    POST_TIMESHEET_LIST : '/work/time-sheet',
    GET_TIMESHEET_LIST : '/work/time-sheet/page',
    GET_TIMESHEET_BY_DATE : '/work/time-sheet/date'
}
