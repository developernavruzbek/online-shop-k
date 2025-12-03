package org.example.onlineshop

import jakarta.servlet.http.HttpSession
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.client.HttpClientErrorException
import java.util.Date


interface CategoryService {

    fun create(req: CategoryRequest)

    fun update(id: Long, req: CategoryRequest)

    fun get(id: Long): CategoryResponse

    fun delete(id: Long)

    fun getAll(pageable: Pageable): Page<CategoryResponse>
}

@Service
class CategoryServiceImpl(
    private val categoryRepository: CategoryRepository,
    private val mapper: CategoryMapper
) : CategoryService {

    @Transactional
    override fun create(req: CategoryRequest) {
        categoryRepository.findByName(req.name)
            ?.let {  throw CategoryNameAlreadyExists()}

        categoryRepository.save(mapper.toEntity(req))
    }

    @Transactional
    override fun update(id: Long, req: CategoryRequest) {

        req.run {
            val category = categoryRepository.findByIdAndDeletedFalse(id)
                ?: throw CategoryNotFound()


            name.let {
                if (id!=category.id && categoryRepository.existsByName(name))
                    throw CategoryNameAlreadyExists()

                category.name = name
            }
            description?.let { category.description = description }
            categoryRepository.save(category)
        }
    }

    override fun get(id: Long): CategoryResponse {
        val category = categoryRepository.findByIdAndDeletedFalse(id)
            ?: throw CategoryNotFound()
        return mapper.toDto(category)
    }

    @Transactional
    override fun delete(id: Long) {
        categoryRepository.findByIdAndDeletedFalse(id)?: throw CategoryNotFound()
        categoryRepository.trash(id)
    }

    override fun getAll(pageable: Pageable): Page<CategoryResponse> =
        categoryRepository.findAllNotDeleted(pageable).map { mapper.toDto(it) }
}



interface UserService{
    fun getAllUsers(pageable: Pageable): Page<UserResponse>
    fun create(userCreateRequest: UserCreateRequest)
    fun getOneUser(id:Long): UserResponse
    fun update(id:Long, userUpdateRequest: UserUpdateRequest)
    fun delete(id:Long)
    fun sigIn(userSignIn: UserSignIn, session: HttpSession)
}


@Service
class UserServiceImpl(
    private val userMapper: UserMapper,
    private val userRepository: UserRepository
): UserService{
    override fun getAllUsers(pageable: Pageable): Page<UserResponse>  = userRepository.findAllNotDeleted(pageable).map { userMapper.toDto(it) }

    override fun create(userCreateRequest: UserCreateRequest) {
        userCreateRequest.run {
            userRepository.existsByUsername(username)
                ?:throw UserNameAlreadyExistsException()

            userRepository.existsByEmail(email)
                ?:throw EmailAlreadyExistsException()

            userRepository.save(userMapper.toEntity(userCreateRequest))
        }
    }

    override fun getOneUser(id: Long): UserResponse {
       val user=  userRepository.findByIdAndDeletedFalse(id)
            ?:throw UserNotFoundException()
        return userMapper.toDto(user)
    }

    override fun update(id: Long, userUpdateRequest: UserUpdateRequest) {
        userUpdateRequest.run {
            val user = userRepository.findByIdAndDeletedFalse(id)?:throw UserNotFoundException()
            username?.let {
                if (id!=user.id && userRepository.existsByUsername(username))
                    throw UserNameAlreadyExistsException()
                user.username = username
            }
             fullName?.let { user.fullName = fullName }

            email?.let {
                if (id!=user.id && userRepository.existsByEmail(email))
                    throw EmailAlreadyExistsException()
                user.email = email
            }
            address?.let { user.address  = address }
            role?.let { user.role = role }

            userRepository.save(user)
        }
    }

    override fun delete(id: Long) {
      userRepository.findByIdAndDeletedFalse(id)?.let{
          userRepository.trash(id)
      }?:throw UserNotFoundException()
     }

    override fun sigIn(userSignIn: UserSignIn, session: HttpSession) {
        val user = userRepository.findByUsername(userSignIn.username)?:throw UserNotFoundException()
       // if(userSignIn.password!=user.password)
       //     throw PasswordIsIncorrect()

        session.setAttribute("currentUserId", user.id)
    }



}

interface ProductService {
    fun create(req: ProductCreateRequest)
    fun get(id: Long): ProductResponse
    fun getAll(pageable: Pageable): Page<ProductResponse>
    fun delete(id: Long)
}

@Service
class ProductServiceImpl(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    private val mapper: ProductMapper
) : ProductService {

    @Transactional
    override fun create(req: ProductCreateRequest) {
        val category = categoryRepository.findByIdAndDeletedFalse(req.categoryId)
            ?: throw CategoryNotFound()

        if (productRepository.existsByNameAndCategory(req.name, category))
            throw ProductNameAlreadyExists()

        productRepository.save(mapper.toEntity(req, category))
    }

    override fun get(id: Long): ProductResponse {
        val product = productRepository.findByIdAndDeletedFalse(id)
            ?: throw ProductNotFound()
        return mapper.toDto(product)
    }

    override fun getAll(pageable: Pageable): Page<ProductResponse> =
        productRepository.findAllNotDeleted(pageable).map { mapper.toDto(it) }

    @Transactional
    override fun delete(id: Long) {
        productRepository.findByIdAndDeletedFalse(id)
            ?: throw ProductNotFound()
        productRepository.trash(id)
    }
}

interface OrderService {
    fun addItemToCart( request: OrderItemCreateRequest, userId: Long)
    fun getOrder(userId: Long): OrderResponse
    fun cancelOrder(orderId:Long, userId:Long)
    fun payOrder(userId: Long, orderId: Long, method: PaymentMethod): Payment
}
@Service
class OrderServiceImpl(
    private val orderRepository: OrderRepository,
    private val orderItemRepository: OrderItemRepository,
    private val userRepository: UserRepository,
    private val productRepository: ProductRepository,
    private val paymentRepository: PaymentRepository

) : OrderService {

    @Transactional
    override fun addItemToCart(request: OrderItemCreateRequest,userId: Long) {
       /* val currentUserId = (session.getAttribute("currentUserId")
            ?: throw NotLoggedInException()) as Long

        val user = userRepository.findByIdAndDeletedFalse(currentUserId)
            ?: throw UserNotFoundException()

        */
       val user =  userRepository.findByIdAndDeletedFalse(userId)
            ?:throw UserNotFoundException()

        val product = productRepository.findByIdAndDeletedFalse(request.productId)
            ?: throw ProductNotFound()


        val order = orderRepository.findByUserAndStatus(user, OrderStatus.PENDING)
            ?: orderRepository.save(
                Order(
                    user = user,
                    status = OrderStatus.PENDING,
                    totalAmount = 0.0
                )
            )

        val totalPrice = request.quantity * product.price
        val orderItem = OrderItem(
            order = order,
            product = product,
            quantity = request.quantity,
            unitPrice = product.price,
            totalPrice = totalPrice
        )
        orderItemRepository.save(orderItem)

        order.totalAmount += totalPrice
        orderRepository.save(order)

    }

    @Transactional
    override fun payOrder(userId: Long, orderId: Long, method: PaymentMethod): Payment {
        val user = userRepository.findByIdAndDeletedFalse(userId)
            ?: throw RuntimeException("USER_NOT_FOUND")

        val order = orderRepository.findByIdAndStatus(orderId, OrderStatus.PENDING)
            ?: throw RuntimeException("PENDING_ORDER_NOT_FOUND")

        // Payment yaratish
        val payment = Payment(
            order = order,
            user = user,
            amount = order.totalAmount,
            method = method,
            status = PaymentStatus.COMPLETED
        )
        paymentRepository.save(payment)

        // Order statusini FINISHED ga o‘zgartirish
        order.status = OrderStatus.FINISHED
        orderRepository.save(order)

        return payment
    }


    override fun getOrder(userId: Long): OrderResponse {
       val user =  userRepository.findByIdAndDeletedFalse(userId)
            ?:throw UserNotFoundException()

        val order = orderRepository.findByUserAndStatus(user, OrderStatus.PENDING)
            ?:throw PendingOrderNotFound()

            val items = orderItemRepository.findAllNotDeleted()
                .filter { it.order.id == order.id }
                .map {
                    OrderItemResponse(
                        productId = it.product.id!!,
                        productName = it.product.name,
                        quantity = it.quantity,
                        unitPrice = it.unitPrice,
                        totalPrice = it.totalPrice
                    )
                }

            return OrderResponse(
                orderId = order.id!!,
                userId = user.id!!,
                status = order.status,
                totalAmount = order.totalAmount,
                items = items
            )
    }

    override fun cancelOrder(orderId: Long, userId:Long) {
        userRepository.findByIdAndDeletedFalse(userId)
            ?: UserNotFoundException()

        val order =  orderRepository.findByIdAndStatus(orderId, OrderStatus.PENDING)
                   ?:throw PendingOrderNotFound()

        if (order.user.id==userId){
          order.status = OrderStatus.CANCELLED
          orderRepository.save(order)
            return
        }
        throw Forbidden()

    }
}

interface StatisticsService {
    fun getPaymentsByUser(userId: Long): List<OrderResponse>
    fun getUserMonthlyStats(userId: Long, month: Int, year: Int): Pair<Int, Double>
    fun getUserProductStats(userId: Long, start: Date, end: Date): Map<Long, Int>
}

@Service
class StatisticsServiceImpl(
    private val userRepository: UserRepository,
    private val orderRepository: OrderRepository,
    private val orderItemRepository: OrderItemRepository
) : StatisticsService {

    override fun getPaymentsByUser(userId: Long): List<OrderResponse> {
        val user = userRepository.findByIdAndDeletedFalse(userId) ?: throw UserNotFoundException()
        val orders = orderRepository.findAllByUserAndStatusNot(user, OrderStatus.CANCELLED)
        return orders.map { order ->
            val items = orderItemRepository.findAllByOrder(order)
                .map { OrderItemResponse(
                    productId = it.product.id!!,
                    productName = it.product.name,
                    quantity = it.quantity,
                    unitPrice = it.unitPrice,
                    totalPrice = it.totalPrice
                ) }
            OrderResponse(order.id!!, user.id!!, order.status, order.totalAmount, items)
        }
    }

    override fun getUserMonthlyStats(userId: Long, month: Int, year: Int): Pair<Int, Double> {
        val user = userRepository.findByIdAndDeletedFalse(userId) ?: throw UserNotFoundException()
        val orders = orderRepository.findAllByUserAndCreatedDateBetween(
            user,
            startOfMonth(year, month),
            endOfMonth(year, month)
        )
        val totalAmount = orders.sumOf { it.totalAmount }
        return Pair(orders.size, totalAmount)
    }

    override fun getUserProductStats(userId: Long, start: Date, end: Date): Map<Long, Int> {
        val user = userRepository.findByIdAndDeletedFalse(userId) ?: throw UserNotFoundException()
        val orders = orderRepository.findAllByUserAndCreatedDateBetween(user, start, end)
        val stats = mutableMapOf<Long, Int>()
        orders.forEach { order ->
            orderItemRepository.findAllByOrder(order).forEach { item ->
                stats[item.product.id!!] = (stats[item.product.id!!] ?: 0) + item.quantity
            }
        }
        return stats
    }

    private fun startOfMonth(year: Int, month: Int): Date {
        val cal = java.util.Calendar.getInstance()
        cal.set(year, month - 1, 1, 0, 0, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return cal.time
    }

    private fun endOfMonth(year: Int, month: Int): Date {
        val cal = java.util.Calendar.getInstance()
        cal.set(year, month - 1, cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH), 23, 59, 59)
        cal.set(java.util.Calendar.MILLISECOND, 999)
        return cal.time
    }
}



