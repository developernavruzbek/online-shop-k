package org.example.onlineshop

import jakarta.servlet.http.HttpSession
import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.Date

@RestController
@RequestMapping("/api/category")
class CategoryController(
    private val categoryService: CategoryService
) {

    @GetMapping
    fun getAllCategories(pageable: Pageable) = categoryService.getAll(pageable)

    @PostMapping
    fun create(@Valid @RequestBody request: CategoryRequest) = categoryService.create(request)

    @GetMapping("/{id}")
    fun getOneCategory(@PathVariable id: Long) = categoryService.get(id)

    @PutMapping("/{id}")
    fun updateCategory(@PathVariable id:Long ,@Valid @RequestBody request: CategoryRequest) = categoryService.update(id,request)

    @DeleteMapping("/{id}")
    fun deleteCategory(@PathVariable id:Long) = categoryService.delete(id)

}
@RestController
@RequestMapping("/api/user")
class UserController(
    private val userService: UserService
){
    @GetMapping
    fun getAllUsers(pageable: Pageable) = userService.getAllUsers(pageable)

    @PostMapping()
    fun createUser(@Valid @RequestBody request: UserCreateRequest ) = userService.create(request)

    @PutMapping("/{id}")
    fun updateUser(@PathVariable id:Long, @Valid @RequestBody userUpdateRequest: UserUpdateRequest) = userService.update(id, userUpdateRequest)

    @GetMapping("/{id}")
    fun getOneUser(@PathVariable id:Long) = userService.getOneUser(id)
    @DeleteMapping("/{id}")
    fun deleteUser(@PathVariable id:Long) = userService.delete(id)

}

@RestController
@RequestMapping("/api/product")
class ProductController(
    private val productService: ProductService
) {

    @GetMapping
    fun getAllProducts(pageable: Pageable) = productService.getAll(pageable)

    @GetMapping("/{id}")
    fun getProduct(@PathVariable id: Long) = productService.get(id)

    @PostMapping
    fun createProduct(@Valid @RequestBody request: ProductCreateRequest) =
        productService.create(request)

    @DeleteMapping("/{id}")
    fun deleteProduct(@PathVariable id: Long) = productService.delete(id)
}

@RestController
@RequestMapping("/api/order")
class OrderController(
    private val orderService: OrderService
) {

    @PostMapping("/{userId}")
    fun addToCart(@RequestBody request: OrderItemCreateRequest,@PathVariable userId :Long) = orderService.addItemToCart(request, userId)

    @GetMapping("/{userId}")
    fun getOderByUserId(@PathVariable userId: Long) = orderService.getOrder(userId)

    @PutMapping("/order/{orderId}/user/{userId}")
    fun cancelOrder(@PathVariable orderId:Long, @PathVariable userId:Long) = orderService.cancelOrder(orderId, userId)

    @PostMapping("/payment/{userId}")
    fun payOrder(
        @PathVariable userId: Long,
        @RequestBody request: PaymentRequest
    ) = orderService.payOrder(userId, request.orderId, request.method)
}
@RestController
@RequestMapping("/api/statistics")
class StatisticsController(
    private val statisticsService: StatisticsService
) {

    @GetMapping("/payments/{userId}")
    fun getPayments(@PathVariable userId: Long) = statisticsService.getPaymentsByUser(userId)

    @GetMapping("/monthly/{userId}")
    fun getMonthlyStats(
        @PathVariable userId: Long,
        @RequestParam month: Int,
        @RequestParam year: Int
    ) = statisticsService.getUserMonthlyStats(userId, month, year)

    @GetMapping("/products/{userId}")
    fun getProductStats(
        @PathVariable userId: Long,
        @RequestParam start: Long,
        @RequestParam end: Long
    ): Map<Long, Int> {
        val startDate = Date(start)
        val endDate = Date(end)
        return statisticsService.getUserProductStats(userId, startDate, endDate)
    }
}
