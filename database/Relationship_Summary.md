## E-Commerce Database Relationship Summary


| Relationship | Type |
|---|---|
| User – Cart | One-to-One |
| User – Address | One-to-Many |
| User – Order | One-to-Many |
| Category – Product | One-to-Many |
| Cart – CartItem | One-to-Many |
| Product – CartItem | One-to-Many |
| Order – OrderItem | One-to-Many |
| Product – OrderItem | One-to-Many |
| Address – Order | One-to-Many (order address is optional) |
| Order – Payment | One-to-One (payment may not exist yet) |

**Note:** `created_at` and `updated_at` are inherited from `BaseModel`. Unique fields are marked `UK`, primary keys `PK`, and foreign keys `FK`.