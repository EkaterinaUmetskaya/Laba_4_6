IF DB_ID(N'university') IS NULL
BEGIN
    CREATE DATABASE university;
END
GO

USE university;
GO

IF OBJECT_ID(N'dbo.enrollments', N'U') IS NOT NULL
    DROP TABLE dbo.enrollments;
IF OBJECT_ID(N'dbo.courses', N'U') IS NOT NULL
    DROP TABLE dbo.courses;
IF OBJECT_ID(N'dbo.students', N'U') IS NOT NULL
    DROP TABLE dbo.students;
GO

CREATE TABLE dbo.students (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(50) NOT NULL,
    age INT NOT NULL,
    group_name NVARCHAR(20) NOT NULL
);
GO

CREATE TABLE dbo.courses (
    id INT IDENTITY(1,1) PRIMARY KEY,
    title NVARCHAR(100) NOT NULL,
    credits INT NOT NULL
);
GO

CREATE TABLE dbo.enrollments (
    id INT IDENTITY(1,1) PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    CONSTRAINT FK_enrollments_students FOREIGN KEY (student_id)
        REFERENCES dbo.students(id) ON DELETE CASCADE,
    CONSTRAINT FK_enrollments_courses FOREIGN KEY (course_id)
        REFERENCES dbo.courses(id) ON DELETE CASCADE
);
GO