package com.elgen.rakshak.di

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

class MockInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        val method = request.method

        val body = when {
            path.contains("admin/auth/login")                              -> ADMIN_LOGIN
            path.contains("admin/dashboard")                               -> ADMIN_DASHBOARD
            path.contains("admin/profile")                                 -> ADMIN_PROFILE
            path.contains("admin/change-requests") && method == "PATCH"   -> CHANGE_REQUEST_ACTION
            path.contains("admin/change-requests")                         -> CHANGE_REQUESTS_LIST
            path.contains("admin/reimbursements") && method == "PATCH"     -> ADMIN_REIMB_ACTION
            path.contains("admin/reimbursements")                          -> ADMIN_REIMB_LIST
            path.contains("auth/otp/send")               -> SEND_OTP
            path.contains("auth/otp/verify")             -> VERIFY_OTP
            path.contains("auth/refresh")                -> REFRESH_TOKEN
            path.contains("carpenters/register")         -> REGISTER_CARPENTER
            path.contains("carpenters/me/stats")         -> HOME_STATS
            path.contains("carpenters/me")               -> CARPENTER_PROFILE
            path.contains("bank-accounts/me")            -> BANK_ACCOUNT
            path.contains("bank-accounts")               -> BANK_ACCOUNT
            path.contains("qr/scan")                     -> QR_SCAN
            path.contains("/scans")                      -> SCAN_HISTORY
            path.contains("wallet")                      -> WALLET
            path.contains("reimbursements") && method == "POST" -> CREATE_REIMBURSEMENT
            path.contains("reimbursements")              -> REIMBURSEMENTS_LIST
            path.contains("notifications/firebase-token")        -> REGISTER_DEVICE_TOKEN
            path.contains("notifications") && method == "PATCH" -> MARK_NOTIFICATION_READ
            path.contains("notifications")               -> NOTIFICATIONS_LIST
            path.contains("banners")                     -> BANNERS
            path.contains("version-config")               -> VERSION_CONFIG
            else                                         -> NOT_FOUND
        }

        return Response.Builder()
            .code(200)
            .message("OK")
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .body(body.trimIndent().toResponseBody("application/json".toMediaType()))
            .addHeader("content-type", "application/json")
            .build()
    }

    companion object {

        private const val SEND_OTP = """
            {
              "success": true,
              "data": {
                "message": "OTP sent successfully",
                "devOtp": "123456"
              },
              "message": null,
              "error": null
            }"""

        private const val VERIFY_OTP = """
            {
              "success": true,
              "data": {
                "registrationRequired": false,
                "otpToken": null,
                "carpenter": {
                  "id": 1,
                  "name": "Ramesh Kumar",
                  "mobile": "9876543210",
                  "email": "ramesh.kumar@example.com",
                  "status": "ACTIVE"
                },
                "tokens": {
                  "tokenType": "Bearer",
                  "accessToken": "mock-access-token-xyz789",
                  "refreshToken": "mock-refresh-token-abc123",
                  "accessTokenExpiresIn": "1d",
                  "refreshTokenExpiresIn": "7d"
                }
              },
              "message": null,
              "error": null
            }"""

        private const val REFRESH_TOKEN = """
            {
              "success": true,
              "data": {
                "tokens": {
                  "accessToken": "mock-access-token-refreshed",
                  "refreshToken": "mock-refresh-token-rotated"
                }
              },
              "message": null,
              "error": null
            }"""

        private const val CARPENTER_PROFILE = """
            {
              "success": true,
              "data": {
                "id": "carp-001",
                "name": "Ramesh Kumar",
                "mobile": "9876543210",
                "email": "ramesh.kumar@example.com",
                "addressLine1": "123 Woodworkers Lane",
                "addressLine2": "Near Town Hall",
                "city": "Mumbai",
                "state": "Maharashtra",
                "pinCode": "400001",
                "status": "ACTIVE",
                "bankAccount": {
                  "id": "bank-001",
                  "accountNumberMasked": "XXXX1234",
                  "ifscCode": "SBIN0001234",
                  "holderName": "Ramesh Kumar",
                  "status": "VERIFIED"
                },
                "walletPoints": 1250
              },
              "message": null,
              "error": null
            }"""

        private const val REGISTER_CARPENTER = """
            {
              "success": true,
              "data": {
                "carpenter": {
                  "id": 2,
                  "name": "New Carpenter",
                  "mobile": "9876543210",
                  "email": null,
                  "status": "PENDING_BANK"
                },
                "tokens": {
                  "tokenType": "Bearer",
                  "accessToken": "mock-access-token-new-user",
                  "refreshToken": "mock-refresh-token-new-user",
                  "accessTokenExpiresIn": "1d",
                  "refreshTokenExpiresIn": "7d"
                }
              },
              "message": null,
              "error": null
            }"""

        private const val HOME_STATS = """
            {
              "success": true,
              "data": {
                "totalScans": 47,
                "totalPoints": 1250,
                "walletPoints": 1250
              },
              "message": null,
              "error": null
            }"""

        private const val BANK_ACCOUNT = """
            {
              "success": true,
              "data": {
                "id": "bank-001",
                "accountNumberMasked": "XXXX1234",
                "ifscCode": "SBIN0001234",
                "holderName": "Ramesh Kumar",
                "status": "VERIFIED"
              },
              "message": null,
              "error": null
            }"""

        private const val QR_SCAN = """
            {
              "success": true,
              "data": {
                "message": "QR scanned successfully! You earned 50 points.",
                "pointsAwarded": 50,
                "totalPoints": 1300,
                "scanId": "scan-new-001",
                "product": {
                  "id": "prod-001",
                  "name": "Premium Teak Wood Panel",
                  "sku": "TW-PANEL-001",
                  "description": "High-quality teak wood panel for premium furniture",
                  "category": "Wood Panels",
                  "imageUrl": null,
                  "pointsValue": 50
                }
              },
              "message": null,
              "error": null
            }"""

        private const val SCAN_HISTORY = """
            {
              "success": true,
              "data": {
                "items": [
                  {
                    "id": "scan-001",
                    "productName": "Premium Teak Wood Panel",
                    "productSku": "TW-PANEL-001",
                    "scannedAt": "2025-04-20T10:30:00Z",
                    "city": "Mumbai",
                    "pointsEarned": 50,
                    "latitude": 19.0760,
                    "longitude": 72.8777,
                    "product": {
                      "id": "prod-001",
                      "name": "Premium Teak Wood Panel",
                      "sku": "TW-PANEL-001",
                      "description": "High-quality teak wood panel for premium furniture",
                      "category": "Wood Panels",
                      "imageUrl": null,
                      "pointsValue": 50
                    }
                  },
                  {
                    "id": "scan-002",
                    "productName": "Rosewood Flooring Kit",
                    "productSku": "RW-FLOOR-002",
                    "scannedAt": "2025-04-18T14:15:00Z",
                    "city": "Pune",
                    "pointsEarned": 75,
                    "latitude": 18.5204,
                    "longitude": 73.8567,
                    "product": {
                      "id": "prod-002",
                      "name": "Rosewood Flooring Kit",
                      "sku": "RW-FLOOR-002",
                      "description": "Premium rosewood flooring for residential use",
                      "category": "Flooring",
                      "imageUrl": null,
                      "pointsValue": 75
                    }
                  },
                  {
                    "id": "scan-003",
                    "productName": "Mahogany Cabinet Set",
                    "productSku": "MH-CAB-003",
                    "scannedAt": "2025-04-15T09:00:00Z",
                    "city": "Nashik",
                    "pointsEarned": 100,
                    "latitude": 19.9975,
                    "longitude": 73.7898,
                    "product": {
                      "id": "prod-003",
                      "name": "Mahogany Cabinet Set",
                      "sku": "MH-CAB-003",
                      "description": "Solid mahogany cabinet set with drawer fittings",
                      "category": "Cabinets",
                      "imageUrl": null,
                      "pointsValue": 100
                    }
                  }
                ],
                "total": 47,
                "page": 1,
                "perPage": 20
              },
              "message": null,
              "error": null
            }"""

        private const val WALLET = """
            {
              "success": true,
              "data": {
                "totalPoints": 1250,
                "inrEquivalent": 1250.00,
                "credits": [
                  {
                    "id": "credit-001",
                    "date": "2025-04-20",
                    "productName": "Premium Teak Wood Panel",
                    "points": 50,
                    "scanId": "scan-001"
                  },
                  {
                    "id": "credit-002",
                    "date": "2025-04-18",
                    "productName": "Rosewood Flooring Kit",
                    "points": 75,
                    "scanId": "scan-002"
                  },
                  {
                    "id": "credit-003",
                    "date": "2025-04-15",
                    "productName": "Mahogany Cabinet Set",
                    "points": 100,
                    "scanId": "scan-003"
                  }
                ]
              },
              "message": null,
              "error": null
            }"""

        private const val CREATE_REIMBURSEMENT = """
            {
              "success": true,
              "data": {
                "id": "reimb-new-001",
                "pointsRequested": 500,
                "inrValue": 500.00,
                "status": "PENDING",
                "createdAt": "2025-04-25T08:00:00Z",
                "adminNote": null,
                "transactionId": null
              },
              "message": null,
              "error": null
            }"""

        private const val REIMBURSEMENTS_LIST = """
            {
              "success": true,
              "data": {
                "items": [
                  {
                    "id": "reimb-001",
                    "pointsRequested": 500,
                    "inrValue": 500.00,
                    "status": "PENDING",
                    "createdAt": "2025-04-10T08:00:00Z",
                    "adminNote": null,
                    "transactionId": null
                  },
                  {
                    "id": "reimb-002",
                    "pointsRequested": 300,
                    "inrValue": 300.00,
                    "status": "APPROVED",
                    "createdAt": "2025-03-20T10:30:00Z",
                    "adminNote": "Approved after verification",
                    "transactionId": "TXN20250320001"
                  },
                  {
                    "id": "reimb-003",
                    "pointsRequested": 200,
                    "inrValue": 200.00,
                    "status": "REJECTED",
                    "createdAt": "2025-03-01T14:00:00Z",
                    "adminNote": "Insufficient scan activity at time of request",
                    "transactionId": null
                  }
                ],
                "total": 3,
                "page": 1,
                "perPage": 20
              },
              "message": null,
              "error": null
            }"""

        private const val NOTIFICATIONS_LIST = """
            {
              "success": true,
              "data": {
                "items": [
                  {
                    "id": "notif-001",
                    "title": "Points Credited",
                    "message": "50 points have been credited to your wallet for scanning Premium Teak Wood Panel.",
                    "isRead": false,
                    "createdAt": "2025-04-20T10:30:00Z",
                    "type": "WALLET_CREDIT"
                  },
                  {
                    "id": "notif-002",
                    "title": "Reimbursement Approved",
                    "message": "Your reimbursement request of ₹300 has been approved.",
                    "isRead": true,
                    "createdAt": "2025-03-20T10:30:00Z",
                    "type": "REIMBURSEMENT_UPDATE"
                  }
                ],
                "total": 2,
                "page": 1,
                "perPage": 20
              },
              "message": null,
              "error": null
            }"""

        private const val REGISTER_DEVICE_TOKEN = """
            {
              "success": true,
              "data": null,
              "message": "Device token registered successfully",
              "error": null
            }"""

        private const val MARK_NOTIFICATION_READ = """
            {
              "success": true,
              "data": {
                "id": "notif-001",
                "title": "Points Credited",
                "message": "50 points have been credited to your wallet.",
                "isRead": true,
                "createdAt": "2025-04-20T10:30:00Z",
                "type": "WALLET_CREDIT"
              },
              "message": null,
              "error": null
            }"""

        private const val BANNERS = """
            {
              "success": true,
              "data": [
                {
                  "id": "banner-001",
                  "imageUrl": "https://placehold.co/800x300/4CAF50/ffffff?text=Earn+Points+on+Every+Scan",
                  "title": "Earn Points on Every Scan",
                  "targetUrl": null
                },
                {
                  "id": "banner-002",
                  "imageUrl": "https://placehold.co/800x300/2196F3/ffffff?text=New+Products+Now+Available",
                  "title": "New Products Now Available",
                  "targetUrl": null
                },
                {
                  "id": "banner-003",
                  "imageUrl": "https://placehold.co/800x300/FF9800/ffffff?text=Redeem+Points+for+Cash",
                  "title": "Redeem Points for Cash",
                  "targetUrl": null
                }
              ],
              "message": null,
              "error": null
            }"""

        // versionCode 3 == the current app/build.gradle.kts versionCode, so this mock is a no-op
        // by default. Bump latestVersionCode above 3 to test the flexible-update dialog, or raise
        // minimumSupportedVersionCode above 3 (or set forceUpdate true) to test the force-update dialog.
        // Set iconTheme to "DIWALI"/"HOLI"/"CHRISTMAS"/"NEW_YEAR" to test the seasonal app-icon
        // alias switch (AppIconTheme.fromKey) — null/unrecognized falls back to DEFAULT.
        private const val VERSION_CONFIG = """
            {
              "success": true,
              "data": {
                "supportWhatsappNumber": "917501857793",
                "minReimbursementPoints": 1000,
                "latestVersionCode": 3,
                "minimumSupportedVersionCode": 1,
                "forceUpdate": false,
                "iconTheme": null
              },
              "message": null,
              "error": null
            }"""

        private const val ADMIN_LOGIN = """
            {
              "success": true,
              "data": {
                "tokens": {
                  "accessToken": "mock-admin-access-token",
                  "refreshToken": "mock-admin-refresh-token"
                },
                "admin": {
                  "id": "admin-001",
                  "name": "Super Admin",
                  "email": "admin@elgen.com",
                  "mobile": null,
                  "roles": ["super_admin"],
                  "isActive": true
                }
              },
              "message": null,
              "error": null
            }"""

        private const val ADMIN_DASHBOARD = """
            {
              "success": true,
              "data": {
                "kpis": {
                  "totalCarpenters": 142,
                  "activeCarpenters": 98,
                  "pendingApprovals": 7,
                  "pendingReimbursements": 12,
                  "totalScansToday": 34,
                  "totalPointsIssued": 8450
                },
                "recentScans": [],
                "recentReimbursements": [
                  {
                    "id": "ar-001",
                    "carpenterId": "carp-001",
                    "carpenterName": "Ramesh Kumar",
                    "carpenterMobile": "9876543210",
                    "pointsRequested": 500,
                    "inrValue": 500.00,
                    "status": "PENDING",
                    "createdAt": "2025-04-25T08:00:00Z",
                    "adminNote": null,
                    "transactionId": null
                  },
                  {
                    "id": "ar-002",
                    "carpenterId": "carp-002",
                    "carpenterName": "Suresh Patel",
                    "carpenterMobile": "9123456789",
                    "pointsRequested": 300,
                    "inrValue": 300.00,
                    "status": "APPROVED",
                    "createdAt": "2025-04-20T10:00:00Z",
                    "adminNote": null,
                    "transactionId": "TXN20250420001"
                  },
                  {
                    "id": "ar-003",
                    "carpenterId": "carp-003",
                    "carpenterName": "Anil Sharma",
                    "carpenterMobile": "9988776655",
                    "pointsRequested": 200,
                    "inrValue": 200.00,
                    "status": "REJECTED",
                    "createdAt": "2025-04-15T09:00:00Z",
                    "adminNote": "Insufficient activity",
                    "transactionId": null
                  }
                ]
              },
              "message": null,
              "error": null
            }"""

        private const val ADMIN_PROFILE = """
            {
              "success": true,
              "data": {
                "id": "admin-001",
                "name": "Super Admin",
                "email": "admin@elgen.com",
                "mobile": null,
                "roles": ["super_admin"],
                "isActive": true
              },
              "message": null,
              "error": null
            }"""

        private const val CHANGE_REQUESTS_LIST = """
            {
              "success": true,
              "data": {
                "items": [
                  {
                    "id": "cr-001",
                    "type": "BANK_ACCOUNT",
                    "status": "PENDING",
                    "carpenterId": "carp-001",
                    "carpenterName": "Ramesh Kumar",
                    "carpenterMobile": "9876543210",
                    "requestedData": {
                      "accountNumber": "XXXX5678",
                      "ifscCode": "HDFC0001234",
                      "holderName": "Ramesh Kumar"
                    },
                    "createdAt": "2025-04-24T10:00:00Z",
                    "note": null,
                    "reviewedAt": null
                  },
                  {
                    "id": "cr-002",
                    "type": "BANK_ACCOUNT",
                    "status": "PENDING",
                    "carpenterId": "carp-004",
                    "carpenterName": "Vikram Singh",
                    "carpenterMobile": "9876501234",
                    "requestedData": {
                      "accountNumber": "XXXX9012",
                      "ifscCode": "ICIC0005678",
                      "holderName": "Vikram Singh"
                    },
                    "createdAt": "2025-04-23T14:30:00Z",
                    "note": null,
                    "reviewedAt": null
                  },
                  {
                    "id": "cr-003",
                    "type": "ADDRESS",
                    "status": "APPROVED",
                    "carpenterId": "carp-002",
                    "carpenterName": "Suresh Patel",
                    "carpenterMobile": "9123456789",
                    "requestedData": {
                      "addressLine1": "456 New Street",
                      "city": "Pune",
                      "state": "Maharashtra",
                      "pinCode": "411001"
                    },
                    "createdAt": "2025-04-10T09:00:00Z",
                    "note": "Verified via documents",
                    "reviewedAt": "2025-04-11T11:00:00Z"
                  }
                ],
                "total": 3,
                "page": 1,
                "perPage": 20
              },
              "message": null,
              "error": null
            }"""

        private const val CHANGE_REQUEST_ACTION = """
            {
              "success": true,
              "data": {
                "id": "cr-001",
                "type": "BANK_ACCOUNT",
                "status": "APPROVED",
                "carpenterId": "carp-001",
                "carpenterName": "Ramesh Kumar",
                "carpenterMobile": "9876543210",
                "requestedData": {
                  "accountNumber": "XXXX5678",
                  "ifscCode": "HDFC0001234",
                  "holderName": "Ramesh Kumar"
                },
                "createdAt": "2025-04-24T10:00:00Z",
                "note": null,
                "reviewedAt": "2025-04-25T12:00:00Z"
              },
              "message": null,
              "error": null
            }"""

        private const val ADMIN_REIMB_LIST = """
            {
              "success": true,
              "data": {
                "items": [
                  {
                    "id": "ar-001",
                    "carpenterId": "carp-001",
                    "carpenterName": "Ramesh Kumar",
                    "carpenterMobile": "9876543210",
                    "pointsRequested": 500,
                    "inrValue": 500.00,
                    "status": "PENDING",
                    "createdAt": "2025-04-25T08:00:00Z",
                    "adminNote": null,
                    "transactionId": null
                  },
                  {
                    "id": "ar-002",
                    "carpenterId": "carp-002",
                    "carpenterName": "Suresh Patel",
                    "carpenterMobile": "9123456789",
                    "pointsRequested": 300,
                    "inrValue": 300.00,
                    "status": "APPROVED",
                    "createdAt": "2025-04-20T10:00:00Z",
                    "adminNote": null,
                    "transactionId": "TXN20250420001"
                  },
                  {
                    "id": "ar-003",
                    "carpenterId": "carp-003",
                    "carpenterName": "Anil Sharma",
                    "carpenterMobile": "9988776655",
                    "pointsRequested": 200,
                    "inrValue": 200.00,
                    "status": "REJECTED",
                    "createdAt": "2025-04-15T09:00:00Z",
                    "adminNote": "Insufficient scan activity",
                    "transactionId": null
                  }
                ],
                "total": 3,
                "page": 1,
                "perPage": 20
              },
              "message": null,
              "error": null
            }"""

        private const val ADMIN_REIMB_ACTION = """
            {
              "success": true,
              "data": {
                "id": "ar-001",
                "carpenterId": "carp-001",
                "carpenterName": "Ramesh Kumar",
                "carpenterMobile": "9876543210",
                "pointsRequested": 500,
                "inrValue": 500.00,
                "status": "APPROVED",
                "createdAt": "2025-04-25T08:00:00Z",
                "adminNote": null,
                "transactionId": "TXN20250425001"
              },
              "message": null,
              "error": null
            }"""

        private const val NOT_FOUND = """
            {
              "success": false,
              "data": null,
              "message": null,
              "error": {
                "code": "NOT_FOUND",
                "message": "Endpoint not found in mock"
              }
            }"""
    }
}
