export interface CreateUserRequestDto {
  firstName: string;
  lastName: string;
  email: string;
  role: string;
}

export interface CreateUserResponseDto {
  id: number;
  message: string;
}
