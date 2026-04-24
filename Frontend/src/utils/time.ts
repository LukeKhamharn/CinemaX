export function convertTo12HourFormat(time: string | null): string {
    if (!time) return '';

    const timePart = time.includes('T') ? time.split('T')[1] : time;
    const [hourStr, minute] = timePart.split(':');
    if (!hourStr || !minute) return '';

    let hour = parseInt(hourStr, 10);
    if (Number.isNaN(hour)) return '';

    const ampm = hour >= 12 ? 'PM' : 'AM';
    hour = hour % 12 || 12; // Convert to 12-hour format
    return `${hour}:${minute} ${ampm}`;
}

export function convertMinutesToHours(minutes: number): string {
    const hours = Math.floor(minutes / 60);
    const remainingMinutes = minutes % 60;
    return `${hours}h ${remainingMinutes}m`;
}

export function convertToMMDDYYYY(date: string): string {
    const [year, month, day] = date.split('-');
    return `${month}/${day}/${year}`;
}