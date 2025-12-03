package org.example.onlineshop

import jakarta.persistence.EntityManager
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.support.JpaEntityInformation
import org.springframework.data.jpa.repository.support.SimpleJpaRepository
import org.springframework.data.repository.NoRepositoryBean
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.util.Date


@NoRepositoryBean
interface BaseRepository<T : BaseEntity> : JpaRepository<T, Long>, JpaSpecificationExecutor<T> {
    fun findByIdAndDeletedFalse(id: Long): T?
    fun trash(id: Long): T?
    fun trashList(ids: List<Long>): List<T?>
    fun findAllNotDeleted(): List<T>
    fun findAllNotDeleted(pageable: Pageable): Page<T>
}


class BaseRepositoryImpl<T : BaseEntity>(
    entityInformation: JpaEntityInformation<T, Long>, entityManager: EntityManager
) : SimpleJpaRepository<T, Long>(entityInformation, entityManager), BaseRepository<T> {

    val isNotDeletedSpecification = Specification<T> { root, _, cb -> cb.equal(root.get<Boolean>("deleted"), false) }

    override fun findByIdAndDeletedFalse(id: Long) = findByIdOrNull(id)?.run { if (deleted) null else this }

    @Transactional
    override fun trash(id: Long): T? = findByIdOrNull(id)?.run {
        deleted = true
        save(this)
    }

    override fun findAllNotDeleted(): List<T> = findAll(isNotDeletedSpecification)
    override fun findAllNotDeleted(pageable: Pageable): Page<T> = findAll(isNotDeletedSpecification, pageable)
    override fun trashList(ids: List<Long>): List<T?> = ids.map { trash(it) }
}



@Repository
interface CategoryRepository : BaseRepository<Category> {
    fun findByName(name: String): Category?
    fun existsByName(name: String): Boolean
}

@Repository
interface ProductRepository : BaseRepository<Product> {
    fun existsByNameAndCategory(nameEn: String, category: Category): Boolean
}

@Repository
interface UserRepository: BaseRepository<User>{
    fun existsByEmail(email: String): Boolean
    fun existsByUsername(username: String): Boolean
    fun findByUsername(username: String): User?
}

@Repository
interface OrderRepository : BaseRepository<Order> {
    fun findByUserAndStatus(user: User, status: OrderStatus): Order?
    fun findByIdAndStatus(id: Long, status: OrderStatus): Order?

    fun findAllByUserAndStatusNot(user: User, status: OrderStatus): List<Order>
    fun findAllByUserAndCreatedDateBetween(user: User, start: Date, end: Date): List<Order>
}

@Repository
interface OrderItemRepository : BaseRepository<OrderItem>{
    fun findAllByOrder(order: Order): List<OrderItem>

}

@Repository
interface PaymentRepository : BaseRepository<Payment> {
    fun findAllByUser(user: User): List<Payment>
}




