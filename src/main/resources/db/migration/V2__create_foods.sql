CREATE TABLE school_meal.foods (
                                   id UNIQUEIDENTIFIER NOT NULL DEFAULT NEWID(),
                                   name NVARCHAR(150) NOT NULL,
                                   code VARCHAR(30) NOT NULL,
                                   category VARCHAR(30) NOT NULL,
                                   measurement_unit VARCHAR(20) NOT NULL,
                                   active BIT NOT NULL DEFAULT 1,
                                   created_at DATETIME2(3) NOT NULL DEFAULT SYSUTCDATETIME(),
                                   updated_at DATETIME2(3) NOT NULL DEFAULT SYSUTCDATETIME(),

                                   CONSTRAINT pk_foods PRIMARY KEY (id),
                                   CONSTRAINT uk_foods_code UNIQUE (code)
);

CREATE INDEX idx_foods_name
    ON school_meal.foods (name);

CREATE INDEX idx_foods_category
    ON school_meal.foods (category);