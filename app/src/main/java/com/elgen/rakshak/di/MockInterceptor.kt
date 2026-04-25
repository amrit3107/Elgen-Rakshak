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
            path.contains("auth/otp/send")        -> SEND_OTP
            path.contains("auth/otp/verify")       -> VERIFY_OTP
            path.contains("carpenters/register")   -> CARPENTER_PROFILE
            path.contains("carpenters/me/stats")   -> HOME_STATS
            path.contains("carpenters/me")         -> CARPENTER_PROFILE
            path.contains("bank-accounts")         -> BANK_ACCOUNT
            path.contains("qr/scan")               -> QR_SCAN
            path.contains("/scans")                -> SCAN_HISTORY
            path.contains("wallet")                -> WALLET
            path.contains("reimbursements") && method == "POST" -> CREATE_REIMBURSEMENT
            path.contains("reimbursements")        -> REIMBURSEMENTS_LIST
            path.contains("banners")               -> BANNERS
            else                                   -> NOT_FOUND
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
                "session_id": "mock-session-abc123"
              },
              "message": null,
              "error": null
            }"""

        private const val VERIFY_OTP = """
            {
              "success": true,
              "data": {
                "token": "mock-bearer-token-xyz789",
                "is_new_user": false,
                "carpenter": {
                  "id": "carp-001",
                  "full_name": "Ramesh Kumar",
                  "mobile": "9876543210",
                  "email": "ramesh.kumar@example.com",
                  "address_line1": "123 Woodworkers Lane",
                  "address_line2": "Near Town Hall",
                  "city": "Mumbai",
                  "state": "Maharashtra",
                  "pin_code": "400001",
                  "status": "ACTIVE",
                  "bank_account": {
                    "id": "bank-001",
                    "account_number_masked": "XXXX1234",
                    "ifsc_code": "SBIN0001234",
                    "account_holder_name": "Ramesh Kumar",
                    "status": "VERIFIED"
                  },
                  "wallet_points": 1250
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
                "full_name": "Ramesh Kumar",
                "mobile": "9876543210",
                "email": "ramesh.kumar@example.com",
                "address_line1": "123 Woodworkers Lane",
                "address_line2": "Near Town Hall",
                "city": "Mumbai",
                "state": "Maharashtra",
                "pin_code": "400001",
                "status": "ACTIVE",
                "bank_account": {
                  "id": "bank-001",
                  "account_number_masked": "XXXX1234",
                  "ifsc_code": "SBIN0001234",
                  "account_holder_name": "Ramesh Kumar",
                  "status": "VERIFIED"
                },
                "wallet_points": 1250
              },
              "message": null,
              "error": null
            }"""

        private const val HOME_STATS = """
            {
              "success": true,
              "data": {
                "total_scans": 47,
                "total_points": 1250,
                "wallet_points": 1250
              },
              "message": null,
              "error": null
            }"""

        private const val BANK_ACCOUNT = """
            {
              "success": true,
              "data": {
                "id": "bank-001",
                "account_number_masked": "XXXX1234",
                "ifsc_code": "SBIN0001234",
                "account_holder_name": "Ramesh Kumar",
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
                "points_awarded": 50,
                "total_points": 1300,
                "scan_id": "scan-new-001",
                "product": {
                  "id": "prod-001",
                  "name": "Premium Teak Wood Panel",
                  "sku": "TW-PANEL-001",
                  "description": "High-quality teak wood panel for premium furniture",
                  "category": "Wood Panels",
                  "image_url": null,
                  "points_value": 50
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
                    "product_name": "Premium Teak Wood Panel",
                    "product_sku": "TW-PANEL-001",
                    "scanned_at": "2025-04-20T10:30:00Z",
                    "city": "Mumbai",
                    "points_earned": 50,
                    "latitude": 19.0760,
                    "longitude": 72.8777,
                    "product": {
                      "id": "prod-001",
                      "name": "Premium Teak Wood Panel",
                      "sku": "TW-PANEL-001",
                      "description": "High-quality teak wood panel for premium furniture",
                      "category": "Wood Panels",
                      "image_url": null,
                      "points_value": 50
                    }
                  },
                  {
                    "id": "scan-002",
                    "product_name": "Rosewood Flooring Kit",
                    "product_sku": "RW-FLOOR-002",
                    "scanned_at": "2025-04-18T14:15:00Z",
                    "city": "Pune",
                    "points_earned": 75,
                    "latitude": 18.5204,
                    "longitude": 73.8567,
                    "product": {
                      "id": "prod-002",
                      "name": "Rosewood Flooring Kit",
                      "sku": "RW-FLOOR-002",
                      "description": "Premium rosewood flooring for residential use",
                      "category": "Flooring",
                      "image_url": null,
                      "points_value": 75
                    }
                  },
                  {
                    "id": "scan-003",
                    "product_name": "Mahogany Cabinet Set",
                    "product_sku": "MH-CAB-003",
                    "scanned_at": "2025-04-15T09:00:00Z",
                    "city": "Nashik",
                    "points_earned": 100,
                    "latitude": 19.9975,
                    "longitude": 73.7898,
                    "product": {
                      "id": "prod-003",
                      "name": "Mahogany Cabinet Set",
                      "sku": "MH-CAB-003",
                      "description": "Solid mahogany cabinet set with drawer fittings",
                      "category": "Cabinets",
                      "image_url": null,
                      "points_value": 100
                    }
                  },
                  {
                    "id": "scan-004",
                    "product_name": "Sal Wood Beam",
                    "product_sku": "SW-BEAM-004",
                    "scanned_at": "2025-04-10T16:45:00Z",
                    "city": "Nagpur",
                    "points_earned": 60,
                    "latitude": 21.1458,
                    "longitude": 79.0882,
                    "product": {
                      "id": "prod-004",
                      "name": "Sal Wood Beam",
                      "sku": "SW-BEAM-004",
                      "description": "Structural sal wood beam for construction",
                      "category": "Beams",
                      "image_url": null,
                      "points_value": 60
                    }
                  },
                  {
                    "id": "scan-005",
                    "product_name": "Bamboo Composite Sheet",
                    "product_sku": "BC-SHEET-005",
                    "scanned_at": "2025-04-05T11:00:00Z",
                    "city": "Mumbai",
                    "points_earned": 40,
                    "latitude": 19.0760,
                    "longitude": 72.8777,
                    "product": {
                      "id": "prod-005",
                      "name": "Bamboo Composite Sheet",
                      "sku": "BC-SHEET-005",
                      "description": "Eco-friendly bamboo composite sheet",
                      "category": "Sheets",
                      "image_url": null,
                      "points_value": 40
                    }
                  }
                ],
                "total": 47,
                "page": 1,
                "per_page": 20
              },
              "message": null,
              "error": null
            }"""

        private const val WALLET = """
            {
              "success": true,
              "data": {
                "total_points": 1250,
                "inr_equivalent": 1250.00,
                "credits": [
                  {
                    "id": "credit-001",
                    "date": "2025-04-20",
                    "product_name": "Premium Teak Wood Panel",
                    "points": 50,
                    "scan_id": "scan-001"
                  },
                  {
                    "id": "credit-002",
                    "date": "2025-04-18",
                    "product_name": "Rosewood Flooring Kit",
                    "points": 75,
                    "scan_id": "scan-002"
                  },
                  {
                    "id": "credit-003",
                    "date": "2025-04-15",
                    "product_name": "Mahogany Cabinet Set",
                    "points": 100,
                    "scan_id": "scan-003"
                  },
                  {
                    "id": "credit-004",
                    "date": "2025-04-10",
                    "product_name": "Sal Wood Beam",
                    "points": 60,
                    "scan_id": "scan-004"
                  },
                  {
                    "id": "credit-005",
                    "date": "2025-04-05",
                    "product_name": "Bamboo Composite Sheet",
                    "points": 40,
                    "scan_id": "scan-005"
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
                "points_requested": 500,
                "inr_value": 500.00,
                "status": "PENDING",
                "created_at": "2025-04-25T08:00:00Z",
                "admin_note": null,
                "transaction_id": null
              },
              "message": null,
              "error": null
            }"""

        private const val REIMBURSEMENTS_LIST = """
            {
              "success": true,
              "data": [
                {
                  "id": "reimb-001",
                  "points_requested": 500,
                  "inr_value": 500.00,
                  "status": "PENDING",
                  "created_at": "2025-04-10T08:00:00Z",
                  "admin_note": null,
                  "transaction_id": null
                },
                {
                  "id": "reimb-002",
                  "points_requested": 300,
                  "inr_value": 300.00,
                  "status": "APPROVED",
                  "created_at": "2025-03-20T10:30:00Z",
                  "admin_note": "Approved after verification",
                  "transaction_id": "TXN20250320001"
                },
                {
                  "id": "reimb-003",
                  "points_requested": 200,
                  "inr_value": 200.00,
                  "status": "REJECTED",
                  "created_at": "2025-03-01T14:00:00Z",
                  "admin_note": "Insufficient scan activity at time of request",
                  "transaction_id": null
                }
              ],
              "message": null,
              "error": null
            }"""

        private const val BANNERS = """
            {
              "success": true,
              "data": [
                {
                  "id": "banner-001",
                  "image_url": "https://placehold.co/800x300/4CAF50/ffffff?text=Earn+Points+on+Every+Scan",
                  "title": "Earn Points on Every Scan",
                  "link_url": null
                },
                {
                  "id": "banner-002",
                  "image_url": "https://placehold.co/800x300/2196F3/ffffff?text=New+Products+Now+Available",
                  "title": "New Products Now Available",
                  "link_url": null
                },
                {
                  "id": "banner-003",
                  "image_url": "https://placehold.co/800x300/FF9800/ffffff?text=Redeem+Points+for+Cash",
                  "title": "Redeem Points for Cash",
                  "link_url": null
                }
              ],
              "message": null,
              "error": null
            }"""

        private const val NOT_FOUND = """
            {
              "success": false,
              "data": null,
              "message": null,
              "error": "Endpoint not found in mock"
            }"""
    }
}
