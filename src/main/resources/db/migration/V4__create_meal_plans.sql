CREATE TABLE school_meal.meal_plans (
                                        id UNIQUEIDENTIFIER NOT NULL DEFAULT NEWID(),
                                        school_id UNIQUEIDENTIFIER NOT NULL,
                                        meal_date DATE NOT NULL,
                                        meal_type VARCHAR(20) NOT NULL,
                                        student_count INT NOT NULL,
                                        status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
                                        created_at DATETIME2(3) NOT NULL DEFAULT SYSUTCDATETIME(),
                                        updated_at DATETIME2(3) NOT NULL DEFAULT SYSUTCDATETIME(),

                                        CONSTRAINT pk_meal_plans PRIMARY KEY (id),

                                        CONSTRAINT fk_meal_plans_school
                                            FOREIGN KEY (school_id)
                                                REFERENCES school_meal.schools(id),

                                        CONSTRAINT ck_meal_plans_student_count
                                            CHECK (student_count > 0),

                                        CONSTRAINT ck_meal_plans_status
                                            CHECK (status IN (
                                                              'DRAFT',
                                                              'APPROVED',
                                                              'EXECUTED',
                                                              'CANCELLED'
                                                )),

                                        CONSTRAINT ck_meal_plans_meal_type
                                            CHECK (meal_type IN (
                                                                 'BREAKFAST',
                                                                 'LUNCH',
                                                                 'SNACK',
                                                                 'DINNER'
                                                ))
);

CREATE INDEX idx_meal_plans_school_id
    ON school_meal.meal_plans(school_id);

CREATE INDEX idx_meal_plans_meal_date
    ON school_meal.meal_plans(meal_date);

CREATE INDEX idx_meal_plans_status
    ON school_meal.meal_plans(status);