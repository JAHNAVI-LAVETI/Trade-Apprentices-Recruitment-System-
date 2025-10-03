CREATE TABLE apprentice_login (
    registration_no VARCHAR(20) PRIMARY KEY,
    password_hash VARCHAR(255) NOT NULL
);

CREATE TABLE trade_apprentice_application (
    id INT AUTO_INCREMENT PRIMARY KEY, 
    apprentice_registration_no VARCHAR(50),  
    dob DATE,  
    name_as_per_ssc VARCHAR(100),  
    gender ENUM('Male', 'Female'),  
    father_name_as_per_ssc VARCHAR(100),  
    category ENUM('SC', 'ST', 'OBC', 'GEN'),  
    mother_name VARCHAR(100),  
    ph ENUM('Yes', 'No'),  
    employee_ward_spouse_ex_employee ENUM('Yes', 'No'),  
    ncvt_scvt ENUM('NCVT', 'SCVT'),  
    ssc_institute_name VARCHAR(100),  
    ssc_institute_state VARCHAR(50),  
    ssc_institute_district VARCHAR(50),  
    cgpa_in_ssc DECIMAL(5, 2), 
    max_marks_of_ssc INT,  
    total_marks_secured_in_ssc INT,  
    percentage_of_marks_of_ssc DECIMAL(5, 2),  
    correspondence_address VARCHAR(255), 
    pincode VARCHAR(10),  
    mobile_no VARCHAR(15),  
    email_id VARCHAR(100),  
    ssc_certificate_path VARCHAR(255),  
    iti_certificate_path VARCHAR(255),  
    photo_path VARCHAR(255), 
    signature_path VARCHAR(255),  
    domicile_certificate_path VARCHAR(255),  
    declaration BOOLEAN,  
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP  
);

