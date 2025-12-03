package org.example.onlineshop

import org.springframework.stereotype.Component

@Component
class CategoryMapper {

    fun toEntity(req: CategoryRequest) : Category{
        return req.run {
            return Category(
                name = name,
                description = description
            )
        }
    }



    fun toDto(category: Category) : CategoryResponse{
        category.run {
            return CategoryResponse(
                id = id!!,
                name  = name,
                description = description,
                createdDate = createdDate.toString()
            )
        }
    }



   /* fun update(category: Category, req: CategoryUpdateRequest) {
        category.name = req.name
        category.description = req.description
    }

    */
}
@Component
class UserMapper{
    fun toEntity(request: UserCreateRequest) : User{
        request.run {
            return User(
                username =   username,
                fullName  = fullName,
                email = email,
                address = address,
                role =  role,
               // password = password,
                balance = balance
                )
        }
    }

    fun toDto(user: User) : UserResponse{
        user.run {
            return UserResponse(
                id = id!!,
                username = username,
                fullName  = fullName,
                email = email,
                address = address,
                role =  role,
                balance
            )
        }
    }

}
@Component
class ProductMapper {

    fun toEntity(request: ProductCreateRequest, category: Category) = Product(
        name = request.name,
        stockCount = request.stockCount,
        price = request.price,
        description = request.description,
        category = category
    )

    fun toDto(product: Product) = ProductResponse(
        id = product.id!!,
        name = product.name,
        stockCount = product.stockCount,
        price = product.price,
        description = product.description,
        categoryName = product.category.name
    )
}



