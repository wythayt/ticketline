import {environment} from "../../../environments/environment";
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {CreateNewsRequest} from "../../dtos/admin/create-news-request";

@Injectable({ providedIn: 'root' })
export class AdminCreateNewsService {
  private readonly apiBase = environment.apiBaseUrl;
  private readonly url = `${this.apiBase}/admin/create-news`;

  constructor(private http: HttpClient) {}

  create(req: CreateNewsRequest, image: File): Observable<any> {
    const formData = new FormData();

    // dto part as application/json
    const dtoBlob = new Blob([JSON.stringify(req)], { type: 'application/json' });
    formData.append('dto', dtoBlob);

    // image part as file
    formData.append('image', image);

    return this.http.post<any>(this.url, formData);
  }
}
