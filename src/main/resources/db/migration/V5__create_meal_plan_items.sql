CREATE TABLE school_meal.meal_plan_items (
                                             id UNIQUEIDENTIFIER NOT NULL DEFAULT NEWID(),
                                             meal_plan_id UNIQUEIDENTIFIER NOT NULL,
                                             food_id UNIQUEIDENTIFIER NOT NULL,
                                             quantity_per_student DECIMAL(12,6) NOT NULL,
                                             total_quantity DECIMAL(12,3) NOT NULL,

                                             CONSTRAINT pk_meal_plan_items PRIMARY KEY (id),

                                             CONSTRAINT fk_meal_plan_items_meal_plan
                                                 FOREIGN KEY (meal_plan_id)
                                                     REFERENCES school_meal.meal_plans(id),

                                             CONSTRAINT fk_meal_plan_items_food
                                                 FOREIGN KEY (food_id)
                                                     REFERENCES school_meal.foods(id),

                                             CONSTRAINT uk_meal_plan_items_food
                                                 UNIQUE (meal_plan_id, food_id),

                                             CONSTRAINT ck_meal_plan_items_quantity
                                                 CHECK (quantity_per_student > 0),

                                             CONSTRAINT ck_meal_plan_items_total_quantity
                                                 CHECK (total_quantity > 0)
);

CREATE INDEX idx_meal_plan_items_food_id
    ON school_meal.meal_plan_items(food_id);