export interface PageDto<T> {
  content: T[];
  page: { size: number, number: number, totalElements: number, totalPages: number };
}
