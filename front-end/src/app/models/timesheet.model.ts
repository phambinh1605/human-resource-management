export interface Timesheet {
    date: string | null;   
    workHours: string;
    otHours: string;
    isHoliday: boolean;
    employeeId: string;
}