import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {environment} from "../../../environments/environment";
import { CreateUserRequestDto, CreateUserResponseDto } from '../../dtos/admin/create-user';


@Injectable({ providedIn: 'root' })
export class AdminCreateUserService {
  private readonly apiBase = environment.apiBaseUrl;
  private readonly url = `${this.apiBase}/admin/create-user`;

  constructor(private http: HttpClient) {}

  create(req: CreateUserRequestDto): Observable<CreateUserResponseDto> {
    return this.http.post<CreateUserResponseDto>(this.url, req);
  }
}
