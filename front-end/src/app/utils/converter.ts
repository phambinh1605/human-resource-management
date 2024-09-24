export function convertRole(role: string): string {
    const roleMap: { [key: string]: string } = {
      'EMPLOYEE': 'Nhân viên',
      'HR': 'Nhân sự',
      'DIRECTOR': 'Ban giám đốc',
      'PM': 'Quản lý dự án',
      'ACCOUNTANT': 'Kế toán',
      'ADMIN': 'Admin'
    };
    return roleMap[role] || role;
}