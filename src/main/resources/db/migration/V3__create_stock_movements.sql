CREATE TABLE school_meal.stock_movements (
                                             id UNIQUEIDENTIFIER NOT NULL DEFAULT NEWID(),
                                             food_id UNIQUEIDENTIFIER NOT NULL,
                                             movement_type VARCHAR(10) NOT NULL,
                                             quantity DECIMAL(12,3) NOT NULL,
                                             description NVARCHAR(255),
                                             created_at DATETIME2(3) NOT NULL DEFAULT SYSUTCDATETIME(),

                                             CONSTRAINT pk_stock_movements
                                                 PRIMARY KEY (id),

                                             CONSTRAINT fk_stock_movements_food
                                                 FOREIGN KEY (food_id)
                                                     REFERENCES school_meal.foods(id),

                                             CONSTRAINT ck_stock_movements_quantity
                                                 CHECK (quantity > 0),

                                             CONSTRAINT ck_stock_movements_type
                                                 CHECK (movement_type IN ('ENTRY', 'EXIT'))
);

CREATE INDEX idx_stock_movements_food_id
    ON school_meal.stock_movements(food_id);

CREATE INDEX idx_stock_movements_type
    ON school_meal.stock_movements(movement_type);

CREATE INDEX idx_stock_movements_created_at
    ON school_meal.stock_movements(created_at);