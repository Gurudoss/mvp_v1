# Security Fixes TODO List

## Status: IN PROGRESS

- [x] 1. Fix hardcoded JWT Secret Key in JwtUtil.java - Use environment variable ✅
- [x] 2. Fix hardcoded Database Credentials in application.properties - Use environment variables ✅
- [x] 3. Fix IDOR vulnerability in DocumentController.getDocuments() - Add ownership check ✅
- [x] 4. Fix FileStorageService.java - Add file type validation ✅
- [ ] 5. Update CORS configuration for production flexibility
