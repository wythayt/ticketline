import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {environment} from "../../environments/environment";
import { UnlockRequestCreateDto } from '../dtos/unlock-request';
import { UnlockResponseDto } from '../dtos/unlock-request';

@Injectable({ providedIn: 'root' })
export class UnlockRequestService {

  private readonly apiBase = environment.apiBaseUrl;
  private readonly unlockUrl = `${this.apiBase}/unlock-requests`;

  constructor(private http: HttpClient) {}

  create(dto: UnlockRequestCreateDto): Observable<UnlockResponseDto> {
    return this.http.post<UnlockResponseDto>(this.unlockUrl, dto);
  }
}
