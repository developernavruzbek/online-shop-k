package org.example.onlineshop

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import java.util.Date

data class BaseMessage(
    val code: Long? = null,
    val message: String? = null
)

data class CategoryRequest(
    @field:NotBlank(message = "Category name bo‘sh bo‘lmasligi kerak")
    @field:Size(min = 2, max = 50, message = "Category name uzunligi 2–50 oralig‘ida bo‘lishi kerak")
    val name: String,

    @field:Size(max = 255, message = "Description maksimal 255ta belgi bo‘lishi mumkin")
    val description: String? = null
)

data class CategoryResponse(
    val id: Long,
    val name: String,
    val description: String?,
    val createdDate: String?
)


data class UserCreateRequest(

    @field:NotBlank(message = "Username bo‘sh bo‘lmasligi kerak")
    @field:Size(max = 50, message = "Username 50 ta belgidan oshmasligi kerak")
    val username: String,

    @field:NotBlank(message = "Full name bo‘sh bo‘lmasligi kerak")
    @field:Size(max = 100, message = "Full name 100 ta belgidan oshmasligi kerak")
    val fullName: String,

    @field:NotBlank(message = "Email bo‘sh bo‘lmasligi kerak")
    @field:Email(message = "Email formati noto‘g‘ri")
    val email: String,

    @field:Size(max = 300, message = "Address 300 ta belgidan oshmasligi kerak")
    val address: String? = null,
    val role: UserRole,
  //  @field:NotNull
    //val password:String,
    val balance: Double?
)


data class UserUpdateRequest(

    @field:Size(max = 50, message = "Username 50 ta belgidan oshmasligi kerak")
    val username: String? = null,

    @field:Size(max = 100, message = "Full name 100 ta belgidan oshmasligi kerak")
    val fullName: String? = null,

    @field:Email(message = "Email formati noto‘g‘ri")
    val email: String? = null,

    @field:Size(max = 300, message = "Address 300 ta belgidan oshmasligi kerak")
    val address: String? = null,

    val role: UserRole? = null,
   // val password:String?,
    val balance: Double?
)

data class UserResponse(
    val id: Long,
    val username: String,
    val fullName: String,
    val email: String,
    val address: String?,
    val role: UserRole,
    val balance: Double?
)
data class UserSignIn(
    val username:String,
   // val password:String
)

data class ProductCreateRequest(
    @field:NotBlank
    @field:Size(min = 2, max = 150)
    val name: String,

    @field:Min(0)
    val stockCount: Long,

    @field:Positive
    val price: Double,

    val description: String?,

    @field:NotNull
    val categoryId: Long
)


data class ProductResponse(
    val id: Long,
    val name: String,
    val stockCount: Long,
    val price: Double,
    val description: String?,
    val categoryName: String
)

data class OrderItemCreateRequest(
    val productId: Long,
    val quantity: Int
)
data class OrderItemResponse(
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double,
    val totalPrice: Double
)
data class OrderResponse(
    val orderId: Long,
    val userId: Long,
    val status: OrderStatus,
    val totalAmount: Double,
    val items: List<OrderItemResponse>
)

data class PaymentRequest(
    val orderId: Long,
    val method: PaymentMethod
)



