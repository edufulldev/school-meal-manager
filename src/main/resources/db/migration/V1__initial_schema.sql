CREATE TABLE school_meal.schools (
                                     id UNIQUEIDENTIFIER NOT NULL DEFAULT NEWID(),
                                     name NVARCHAR(150) NOT NULL,
                                     code VARCHAR(30) NOT NULL,
                                     student_count INT NOT NULL,
                                     active BIT NOT NULL DEFAULT 1,
                                     created_at DATETIME2(3) NOT NULL DEFAULT SYSUTCDATETIME(),
                                     updated_at DATETIME2(3) NOT NULL DEFAULT SYSUTCDATETIME(),

                                     CONSTRAINT pk_schools PRIMARY KEY (id),

                                     CONSTRAINT uk_schools_code UNIQUE (code),

                                     CONSTRAINT ck_schools_student_count
                                         CHECK (student_count >= 0)
);

CREATE INDEX idx_schools_name
    ON school_meal.schools (name);
