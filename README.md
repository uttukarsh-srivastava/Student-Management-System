🎓 Student Management System

A Java Swing-based desktop application integrated with a MySQL database using JDBC, designed to manage student records efficiently. The system supports CRUD operations, search, sorting, and record modification through a user-friendly GUI. Built with a modular design and dynamic table models for scalability and performance.


✨ Features

➕ Add New Student records

📑 View All Students in a dynamic JTable

✏️ Update & Modify Records seamlessly

🗑️ Delete Student Data with confirmation

🔍 Search & Sort Students by ID, name, or other attributes

🖥️ Interactive Swing GUI for smooth user experience

⚙️ JDBC Integration with MySQL for persistence

📂 Modular Design for easy maintenance and scalability


📂 Project Structure
Student-Management-System/
│── src/
│   │── dao/              # Database access objects (JDBC logic)  
│   │── model/            # Student model class  
│   │── ui/               # Swing GUI components  
│   │── util/             # Database connection utility  
│   │── Main.java         # Entry point  
│── database/
│   │── students.sql      # MySQL schema & sample data  
│── README.md  
