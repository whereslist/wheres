export interface OpeningHourRequest {
    dayOfWeek: number;
    openingTime: string;
    closingTime: string;
    isClosed?: boolean;
}
