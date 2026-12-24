# marketplace

University Project to learn better Java and Spring Boot. I'm going to build a look alike of Emag.

It is an online shop with many sellers and three roles:

- **Buyer:** searches products, fills the cart, places orders and can cancel them
- **Seller:** adds products with photos and sees what sells best
- **Admin:** approves sellers and manages users, orders and categories

> **The focus of this project is the backend**, written in Java with Spring Boot.
> The frontend is generated with AI. It is there so that the backend can be used from a real website.

## Technologies

| Part | Used |
|---|---|
| **Backend** | Java 21, Spring Boot 4, Spring Web MVC, Spring Data JPA, Spring Security, Spring Cache, Spring Mail, Bean Validation, Lombok, Maven |
| **Database** | MySQL |
| **Frontend** (generated with AI) | JavaScript, React, Vite |

## The backend

### Accounts and security
- Login with a session. Passwords are hashed with BCrypt.
- Every address of the API is open only to the right role (`SecurityConfig`).
- After register, the user gets an **email with a link** and can't log in until they open it. The link works for 24 hours, and a new one can be sent after a minute.
- If the email can't be sent, the account isn't created either, because both happen in the same transaction.
- A user can ask to become a seller, and the admin approves or rejects the request. The admin can also block accounts.

### Products and catalog
- Search by name, filter by category and price, sorting and pages, all done in the database.
- Sellers can change only their own products.
- Products are hidden, not deleted, because old orders still point to them.
- **Photo upload:** JPG, PNG or WebP, at most 5 MB. The type is checked from the content of the file, not from its name. The photos are kept in a folder, and the database has only their address.

### Cart and orders
- Checkout is **one transaction**: it checks the stock, lowers it, creates the order and empties the cart. If something fails, nothing is saved.
- The total is calculated on the server, never taken from the browser.
- An order keeps the price from the moment of purchase, so later changes don't affect it.
- **Two buyers, one last product:** with `@Version` (optimistic locking) only one of them gets it.
- An order goes from `PLACED` to `SHIPPED` to `DELIVERED`. It can be canceled only while it is `PLACED`, and then the products go back in stock.

### Dashboards
- **Seller:** sales of a month, sales per day, best day, best and worst product, and statistics for each product.
- **Admin:** the same numbers for the whole shop, top products, top sellers, orders to ship and seller requests.

### Other parts
- **Cache:** the logged-in user and the categories are kept in memory and cleared when they change.
- **Errors:** a `GlobalExceptionHandler` gives all errors the same shape: status, message and time.
- **Validation:** the data that comes in is checked in the DTOs, so entities are never sent or received directly.

### Database

The tables are created automatically from the JPA entities.

```mermaid
erDiagram
    USERS ||--o| CART : has
    USERS ||--o| VERIFICATION_TOKEN : confirms
    USERS ||--o{ PRODUCT : sells
    USERS ||--o{ ORDERS : places
    CATEGORY ||--o{ PRODUCT : contains
    CART ||--o{ CART_ITEM : contains
    PRODUCT ||--o{ CART_ITEM : "is in"
    ORDERS ||--|{ ORDER_ITEM : contains
    PRODUCT ||--o{ ORDER_ITEM : "is in"
```

### Structure

```
backend/src/main/java/ro/alexandru/marketplace
├── controller   the addresses of the API
├── service      the rules of the shop
├── repository   the database queries
├── entity       the tables
├── dto          what the API receives and sends
├── security     login and roles
├── cache        the user kept in memory
├── config       cache settings, first admin account
└── exceptions   one place for all errors
```

