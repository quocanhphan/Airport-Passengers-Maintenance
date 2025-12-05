# Airport Passenger Maintenance System

Airport passenger management desktop app (Java + SQL Server).  
Course project for **Principles of Database Management** – International University (IU), Vietnam National University – Ho Chi Minh City.

## Project Overview

A comprehensive system to manage airport operations:
- Passenger information
- Flights & schedules
- Luggage tracking
- Staff (pilots, cabin crew, ground staff)
- Direct SQL query execution

## System Requirements

- **Java**: JDK 17 or higher  
- **Maven**: 3.6+  
- **Microsoft SQL Server**: AirportDB already created  
- **SQL Server JDBC Driver**: configured in `pom.xml`

## Project Structure

```
QANH_AirportPassengerMainternance/
├── src/
│   └── main/
│       └── java/
│           └── vn/
│               └── iuhcm/
│                   └── airport/
│                       ├── AirportMain.java          # Main class
│                       ├── config/
│                       │   └── DatabaseConnection.java
│                       ├── model/
│                       │   ├── Passenger.java
│                       │   ├── Flight.java
│                       │   ├── Ticket.java
│                       │   ├── Luggage.java
│                       │   └── Employee.java
│                       ├── dao/
│                       │   ├── PassengerDAO.java
│                       │   ├── FlightDAO.java
│                       │   ├── LuggageDAO.java
│                       │   └── EmployeeDAO.java
│                       ├── util/
│                       │   └── SQLQueryExecutor.java
│                       └── gui/
│                           ├── AirportMainFrame.java
│                           └── components/
│                               ├── SQLQueryPanel.java
│                               ├── PassengerManagementPanel.java
│                               ├── FlightManagementPanel.java
│                               ├── LuggageManagementPanel.java
│                               └── EmployeeManagementPanel.java
├── docs/                      # Project docs
├── data_APM/                  # CSV (reference only)
├── Schema.sql                 # Database schema
├── pom.xml                    # Maven configuration
└── README.md
```

## Database Configuration

Configured in `src/main/java/vn/iuhcm/airport/config/DatabaseConnection.java`:

```java
private static final String CONNECTION_URL = 
    "jdbc:sqlserver://qanhbuncha\\SQLEXPRESS:1433;databaseName=AirportDB;user=sa;password=123456789;encrypt=false;trustServerCertificate=true";
```

**Note**: Update this string to match your server credentials if different.

### Default connection info
- **Server**: qanhbuncha\SQLEXPRESS
- **Port**: 1433
- **Database**: AirportDB
- **Username**: sa
- **Password**: 123456789

## Setup & Run

### 1. Clone or download
```bash
cd QANH_AirportPassengerMainternance
```

### 2. Build with Maven
```bash
mvn clean install
```

### 3. Run the app

#### Option 1: Maven
```bash
mvn exec:java -Dexec.mainClass="vn.iuhcm.airport.AirportMain"
```

#### Option 2: JAR
```bash
mvn package
java -jar target/airport-passenger-maintenance-1.0.0.jar
```

#### Option 3: IDE
- Open in IntelliJ IDEA / Eclipse / VS Code  
- Run class `vn.iuhcm.airport.AirportMain`

## Key Features

1) Passengers  
- List, search/filter (All/ID/Passport/Name/Nation)  
- Pagination; CRUD (Add/Edit/Delete)  
- View details (phone numbers, travel history on demand)

2) Flights  
- List, search/filter (All/ID/Number/Route/Status)  
- Pagination; CRUD (Add/Edit/Delete)  
- View schedule, status, aircraft

3) Luggage  
- List, search by ID/ticket/status  
- Track weight/status

4) Employees  
- List, search; categorize Pilot/CabinCrew/GroundStaff  
- View role-specific details

5) SQL Query Executor  
- Run ad-hoc SQL (SELECT/INSERT/UPDATE/DELETE)  
- Preset queries (row counts, upcoming flights, luggage stats, top passengers)  
- Shows execution time and row count; table result view

6) Login & Role  
- Login (Username/Password), basic Register  
- Status bar shows user/role (Admin/Viewer)

## Database Schema

16 tables:  
- Core: `Aircraft`, `Employee`, `Passenger`, `Flight`, `Ticket`, `Boarding`, `Luggage`, `Security`  
- Supporting: `Passenger_PhonNum`, `Passenger_TravelHistory`, `Employee_PhonNum`, `Pilot`, `CabinCrew`, `GroundStaff`, `Assignee`, `Security_RestrictedItemsFound`

See `Schema.sql` for full details.

## Architecture

- **Patterns**: DAO, Singleton (DB connection), MVC  
- **Layers**: Model, DAO (CRUD), GUI (Swing), Utility (SQL executor)

## Troubleshooting

Database connection  
1) Ensure SQL Server is running  
2) Check `DatabaseConnection.java` credentials  
3) Firewall not blocking 1433  
4) AirportDB exists with tables

Compile issues  
1) JDK 17+ installed  
2) `mvn clean install` to fetch deps  
3) Verify `pom.xml`

Runtime issues  
1) JDBC driver present (pom)  
2) Classpath intact

## Future Work
- More CRUD forms for other entities  
- Reports & analytics  
- Export to Excel/PDF  
- Stronger auth/authorization  
- Logging & better error handling

## Authors
Course project for **Principles of Database Management**, International University (IU), VNU-HCMC.

## License
For educational use.

---

**Note**: Ensure database `AirportDB` exists and has data before running. See `Schema.sql` to create the schema if needed.
# Airport Passenger Maintenance System

Hệ thống quản lý hành khách sân bay - Ứng dụng Java Desktop kết nối SQL Server.  
Dự án phục vụ môn **Principles of Database Management** – International University (IU), Vietnam National University – Ho Chi Minh City.

## Mô tả dự án

Hệ thống quản lý toàn diện cho các hoạt động tại sân bay, bao gồm:
- Quản lý thông tin hành khách
- Quản lý chuyến bay và lịch trình
- Theo dõi hành lý
- Quản lý nhân viên (phi công, tiếp viên, nhân viên mặt đất)
- Thực thi SQL queries trực tiếp

## Yêu cầu hệ thống

- **Java**: JDK 17 hoặc cao hơn
- **Maven**: 3.6+ (để build project)
- **Microsoft SQL Server**: SQL Server với database AirportDB đã được tạo sẵn
- **SQL Server JDBC Driver**: Đã được cấu hình trong `pom.xml`

## Cấu trúc dự án

```
QANH_AirportPassengerMainternance/
├── src/
│   └── main/
│       └── java/
│           └── vn/
│               └── iuhcm/
│                   └── airport/
│                       ├── AirportMain.java          # Main class
│                       ├── config/
│                       │   └── DatabaseConnection.java
│                       ├── model/                   # Model classes
│                       │   ├── Passenger.java
│                       │   ├── Flight.java
│                       │   ├── Ticket.java
│                       │   ├── Luggage.java
│                       │   └── Employee.java
│                       ├── dao/                     # Data Access Objects
│                       │   ├── PassengerDAO.java
│                       │   ├── FlightDAO.java
│                       │   ├── LuggageDAO.java
│                       │   └── EmployeeDAO.java
│                       ├── util/
│                       │   └── SQLQueryExecutor.java
│                       └── gui/                     # GUI components
│                           ├── AirportMainFrame.java
│                           └── components/
│                               ├── SQLQueryPanel.java
│                               ├── PassengerManagementPanel.java
│                               ├── FlightManagementPanel.java
│                               ├── LuggageManagementPanel.java
│                               └── EmployeeManagementPanel.java
├── docs/                      # Tài liệu dự án
├── data_APM/                  # CSV files (reference only)
├── Schema.sql                 # Database schema
├── pom.xml                    # Maven configuration
└── README.md                  # File này
```

## Cấu hình Database

Database connection được cấu hình trong `src/main/java/vn/iuhcm/airport/config/DatabaseConnection.java`:

```java
private static final String CONNECTION_URL = 
    "jdbc:sqlserver://qanhbuncha\\SQLEXPRESS:1433;databaseName=AirportDB;user=sa;password=123456789;encrypt=false;trustServerCertificate=true";
```

**Lưu ý**: Nếu thông tin kết nối database của bạn khác, vui lòng cập nhật trong file `DatabaseConnection.java`.

### Thông tin kết nối mặc định:
- **Server**: qanhbuncha\SQLEXPRESS
- **Port**: 1433
- **Database**: AirportDB
- **Username**: sa
- **Password**: 123456789

## Hướng dẫn cài đặt và chạy

### 1. Clone hoặc tải project

```bash
cd QANH_AirportPassengerMainternance
```

### 2. Build project với Maven

```bash
mvn clean install
```

### 3. Chạy ứng dụng

#### Cách 1: Sử dụng Maven
```bash
mvn exec:java -Dexec.mainClass="vn.iuhcm.airport.AirportMain"
```

#### Cách 2: Tạo JAR và chạy
```bash
mvn package
java -jar target/airport-passenger-maintenance-1.0.0.jar
```

#### Cách 3: Chạy trực tiếp từ IDE
- Mở project trong IDE (IntelliJ IDEA, Eclipse, VS Code)
- Chạy class `vn.iuhcm.airport.AirportMain`

## Tính năng chính

### 1. Quản lý Hành khách (Passengers)
- Xem danh sách tất cả hành khách
- Tìm kiếm hành khách theo ID, tên, passport, email
- Xem chi tiết thông tin hành khách (số điện thoại, lịch sử đi lại)

### 2. Quản lý Chuyến bay (Flights)
- Xem danh sách tất cả chuyến bay
- Tìm kiếm chuyến bay theo số hiệu, điểm đi/đến, trạng thái
- Hiển thị thông tin chi tiết: thời gian khởi hành/đến, máy bay

### 3. Quản lý Hành lý (Luggage)
- Xem danh sách, tìm kiếm theo ID/ticket/status
- Theo dõi trọng lượng và trạng thái hành lý

### 4. Quản lý Nhân viên (Employees)
- Xem danh sách, phân loại (Pilot/CabinCrew/GroundStaff)
- Xem chi tiết theo từng loại nhân viên

### 5. SQL Query Executor
- Nhập và thực thi SQL queries trực tiếp
- Preset queries (đếm rows, flights 7 ngày tới, thống kê luggage, top passengers)
- Hiển thị thời gian thực thi và số dòng kết quả
- Hỗ trợ SELECT/INSERT/UPDATE/DELETE, xem kết quả dạng bảng

### 6. Đăng nhập & Vai trò (Login & Role)
- Màn hình Login (Username/Password), Register cơ bản
- Hiển thị user/role ở status bar; role Admin/Viewer (cơ bản)

### 7. Pagination & Filtering
- Passengers: phân trang, filter theo All/ID/Passport/Name/Nation; CRUD (Add/Edit/Delete)
- Flights: phân trang, filter theo All/ID/Number/Route/Status; CRUD (Add/Edit/Delete)
- Employees/Flights/Passengers: search + filter, bảng dễ đọc

## Cấu trúc Database

Database bao gồm 16 bảng:

### Core Tables:
- `Aircraft` - Thông tin máy bay
- `Employee` - Thông tin nhân viên
- `Passenger` - Thông tin hành khách
- `Flight` - Thông tin chuyến bay
- `Ticket` - Thông tin vé
- `Boarding` - Thông tin boarding pass
- `Luggage` - Thông tin hành lý
- `Security` - Nhật ký an ninh

### Supporting Tables:
- `Passenger_PhonNum` - Số điện thoại hành khách
- `Passenger_TravelHistory` - Lịch sử đi lại
- `Employee_PhonNum` - Số điện thoại nhân viên
- `Pilot` - Thông tin phi công
- `CabinCrew` - Thông tin tiếp viên
- `GroundStaff` - Thông tin nhân viên mặt đất
- `Assignee` - Phân công nhân viên cho chuyến bay
- `Security_RestrictedItemsFound` - Vật phẩm bị cấm

Xem file `Schema.sql` để biết chi tiết cấu trúc database.

## Kiến trúc hệ thống

### Design Patterns được sử dụng:
- **DAO Pattern**: Tách biệt logic truy cập database
- **Singleton Pattern**: Quản lý database connection
- **MVC Pattern**: Tách biệt Model, View, Controller

### Các lớp chính:
- **Model Classes**: Đại diện cho các entity trong database
- **DAO Classes**: Xử lý các thao tác CRUD với database
- **GUI Components**: Giao diện người dùng với Swing
- **Utility Classes**: Các tiện ích hỗ trợ (SQL executor)

## Troubleshooting

### Lỗi kết nối database
1. Kiểm tra SQL Server đã chạy chưa
2. Kiểm tra thông tin kết nối trong `DatabaseConnection.java`
3. Kiểm tra firewall có chặn port 1433 không
4. Kiểm tra database `AirportDB` đã được tạo chưa

### Lỗi compile
1. Đảm bảo đã cài đặt JDK 17+
2. Chạy `mvn clean install` để tải dependencies
3. Kiểm tra file `pom.xml` có đúng không

### Lỗi runtime
1. Kiểm tra SQL Server JDBC driver đã được tải trong `pom.xml`
2. Kiểm tra classpath có đầy đủ dependencies không

## Phát triển tiếp

Các tính năng có thể mở rộng:
- Thêm chức năng CRUD đầy đủ (Create, Update, Delete)
- Thêm form nhập liệu cho các entity
- Thêm báo cáo và thống kê
- Export dữ liệu ra Excel/PDF
- Thêm authentication và authorization
- Thêm logging và error handling nâng cao

## Tác giả

Dự án được phát triển cho môn học Principles of Database Management.

## License

Dự án này được tạo cho mục đích học tập.

---

**Lưu ý**: Đảm bảo database `AirportDB` đã được tạo và có dữ liệu trước khi chạy ứng dụng. Xem file `Schema.sql` để tạo database schema nếu cần.

