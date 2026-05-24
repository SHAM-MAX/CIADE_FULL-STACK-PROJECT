import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http'; // Import withInterceptors

import { routes } from './app.routes';
import { authInterceptor } from './auth.interceptor'; // Import the file you just created

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    
    // 👇 THIS LINE ENABLES THE INTERCEPTOR
    provideHttpClient(withInterceptors([authInterceptor])) 
  ]
};