 
let students = [];
let editStudentId = null;
let currentPage = 1;
let currentDisplayList = [];

const API_URL = "http://localhost:8080";

// ==============================
// LOAD STUDENTS
// ==============================
async function loadStudents() {
    try {
        const response = await fetch(`${API_URL}/students`);

        if (!response.ok) {
            throw new Error("Unable to load students");
        }

        const data = await response.json();

        students = data.map(student => ({
            id: student.id ?? student.student_id,
            name: student.name ?? student.student_name,
            age: student.age,
            course: student.course,
            marks: student.marks
        }));

        currentPage = 1;
        displayStudents();
        displayPerformanceChart();
        loadAttendanceStudents();
        await loadAttendance();

    } catch (error) {
        console.error("Loading Error:", error);
        alert("Students load avvaledu. Java server check cheyyi.");
    }
}

// ==============================
// DISPLAY STUDENTS
// ==============================
function displayStudents(list = students) {
    const table = document.getElementById("studentList");

    if (!table) return;

    table.innerHTML = "";
    currentDisplayList = list;

    const total = students.length;
    const marksList = students.map(s => Number(s.marks));

    const average = total > 0
        ? marksList.reduce((sum, marks) => sum + marks, 0) / total
        : 0;

    document.getElementById("studentCount").innerText = total;
    document.getElementById("totalStudents").innerText = total;
    document.getElementById("averageMarks").innerText = average.toFixed(2);

    document.getElementById("highestMarks").innerText =
        total > 0 ? Math.max(...marksList) : 0;

    document.getElementById("lowestMarks").innerText =
        total > 0 ? Math.min(...marksList) : 0;

    const studentsPerPage = 5;
    const totalPages = Math.max(1, Math.ceil(list.length / studentsPerPage));

    if (currentPage > totalPages) {
        currentPage = totalPages;
    }

    const start = (currentPage - 1) * studentsPerPage;
    const paginatedStudents = list.slice(start, start + studentsPerPage);

    paginatedStudents.forEach(student => {
        const row = table.insertRow();

        row.insertCell(0).innerText = student.id;
        row.insertCell(1).innerText = student.name;
        row.insertCell(2).innerText = student.age;
        row.insertCell(3).innerText = student.course;
        row.insertCell(4).innerText = student.marks;

        const actionCell = row.insertCell(5);

        const editButton = document.createElement("button");
        editButton.innerText = "Edit";
        editButton.onclick = () => editStudent(student.id);
        actionCell.appendChild(editButton);

        const deleteButton = document.createElement("button");
        deleteButton.innerText = "Delete";
        deleteButton.style.backgroundColor = "red";
        deleteButton.style.color = "white";
        deleteButton.style.marginLeft = "5px";
        deleteButton.onclick = () => deleteStudent(student.id);
        actionCell.appendChild(deleteButton);

        const marks = Number(student.marks);

        const grade = marks >= 90 ? "A+" :
            marks >= 80 ? "A" :
            marks >= 70 ? "B" :
            marks >= 60 ? "C" : "D";

        const gradeCell = row.insertCell(6);
        gradeCell.innerText = grade;
        gradeCell.classList.add("grade-" + grade.replace("+", "plus"));
    });

    document.getElementById("pageNumber").innerText =
        currentPage + " / " + totalPages;
}

// ==============================
// ADD STUDENT
// ==============================
async function addStudent() {
    const student = {
        id: Number(document.getElementById("studentId").value),
        name: document.getElementById("studentName").value.trim(),
        age: Number(document.getElementById("age").value),
        course: document.getElementById("course").value.trim(),
        marks: Number(document.getElementById("marks").value)
    };

    if (
        !student.id ||
        !student.name ||
        !student.age ||
        !student.course ||
        document.getElementById("marks").value === ""
    ) {
        alert("Please enter all student details");
        return;
    }

    if (student.marks < 0 || student.marks > 100) {
        alert("Marks should be between 0 and 100");
        return;
    }

    try {
        const response = await fetch(`${API_URL}/addStudent`, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: new URLSearchParams(student).toString()
        });

        const result = await response.text();

        console.log("Add Status:", response.status);
        console.log("Add Response:", result);

        if (!response.ok) {
            throw new Error(result || "Unable to add student");
        }

        alert("Student added successfully!");

        clearForm();
        await loadStudents();

    } catch (error) {
        console.error("Add Error:", error);
        alert("Student add failed: " + error.message);
    }
}

// ==============================
// EDIT STUDENT
// ==============================
function editStudent(id) {
    const student = students.find(
        s => Number(s.id) === Number(id)
    );

    if (!student) {
        alert("Student not found");
        return;
    }

    document.getElementById("studentId").value = student.id;
    document.getElementById("studentName").value = student.name;
    document.getElementById("age").value = student.age;
    document.getElementById("course").value = student.course;
    document.getElementById("marks").value = student.marks;

    editStudentId = student.id;

    document.getElementById("submitBtn").innerText = "Update Student";
}

// ==============================
// UPDATE STUDENT
// ==============================
async function updateStudent() {
    const student = {
        id: Number(document.getElementById("studentId").value),
        name: document.getElementById("studentName").value.trim(),
        age: Number(document.getElementById("age").value),
        course: document.getElementById("course").value.trim(),
        marks: Number(document.getElementById("marks").value)
    };

    if (
        !student.id ||
        !student.name ||
        !student.age ||
        !student.course ||
        document.getElementById("marks").value === ""
    ) {
        alert("Please enter all student details");
        return;
    }

    try {
        const response = await fetch(`${API_URL}/updateStudent`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: new URLSearchParams(student).toString()
        });

        const result = await response.text();

        console.log("Update Status:", response.status);
        console.log("Update Response:", result);

        if (
            !response.ok ||
            !result.includes("Student Updated Successfully")
        ) {
            throw new Error(result || "Unable to update student");
        }

        alert("Student updated successfully!");

        clearForm();
        await loadStudents();

    } catch (error) {
        console.error("Update Error:", error);
        alert("Student update failed: " + error.message);
    }
}

// ==============================
// ADD OR UPDATE
// ==============================
function handleSubmit() {
    if (editStudentId !== null) {
        updateStudent();
    } else {
        addStudent();
    }
}

// ==============================
// DELETE STUDENT
// ==============================
async function deleteStudent(id) {
    console.log("Delete function called. Student ID:", id);

    if (!confirm("Are you sure you want to delete this student?")) {
        return;
    }

    try {
        const response = await fetch(
            `${API_URL}/deleteStudent?id=${encodeURIComponent(id)}`,
            {
                method: "DELETE"
            }
        );

        const result = await response.text();

        console.log("Delete Status:", response.status);
        console.log("Delete Response:", result);

        if (!response.ok) {
            throw new Error(result || "Unable to delete student");
        }

        alert("Student deleted successfully!");

        await loadStudents();

    } catch (error) {
        console.error("Delete Error:", error);
        alert("Student delete failed: " + error.message);
    }
}

// ==============================
// SEARCH STUDENT
// ==============================
function searchStudent() {
    const searchValue = document
        .getElementById("search").value.toLowerCase().trim();

    const filteredStudents = students.filter(student =>
        String(student.id).toLowerCase().includes(searchValue) ||
        String(student.name).toLowerCase().includes(searchValue) ||
        String(student.course).toLowerCase().includes(searchValue)
    );

    currentPage = 1;
    displayStudents(filteredStudents);
}

// ==============================
// SORT STUDENTS
// ==============================
function sortStudents() {
    const sortValue = document.getElementById("sortOptions").value;
    let sortedList = [...students];

    if (sortValue === "id") {
        sortedList.sort((a, b) => Number(a.id) - Number(b.id));
    } else if (sortValue === "name") {
        sortedList.sort((a, b) => a.name.localeCompare(b.name));
    } else if (sortValue === "high") {
        sortedList.sort((a, b) => Number(b.marks) - Number(a.marks));
    } else if (sortValue === "low") {
        sortedList.sort((a, b) => Number(a.marks) - Number(b.marks));
    }

    currentPage = 1;
    displayStudents(sortedList);
}

// ==============================
// EXPORT TO EXCEL (CSV)
// ==============================
function exportStudents() {
    if (students.length === 0) {
        alert("No student data to export");
        return;
    }

    let csv = "ID,Name,Age,Course,Marks,Grade\n";

    students.forEach(student => {
        const marks = Number(student.marks);

        const grade = marks >= 90 ? "A+" :
            marks >= 80 ? "A" :
            marks >= 70 ? "B" :
            marks >= 60 ? "C" : "D";

        const row = [
            student.id,
            `"${String(student.name).replace(/"/g, '""')}"`,
            student.age,
            `"${String(student.course).replace(/"/g, '""')}"`,
            student.marks,
            grade
        ];

        csv += row.join(",") + "\n";
    });

    const blob = new Blob([csv], {
        type: "text/csv;charset=utf-8;"
    });

    const link = document.createElement("a");
    const url = URL.createObjectURL(blob);

    link.href = url;
    link.download = "Student_Details.csv";
    link.click();

    URL.revokeObjectURL(url);
}

// ==============================
// NEXT PAGE
// ==============================
function nextPage() {
    const totalPages = Math.ceil(currentDisplayList.length / 5);

    if (currentPage < totalPages) {
        currentPage++;
        displayStudents(currentDisplayList);
    }
}

// ==============================
// PREVIOUS PAGE
// ==============================
function previousPage() {
    if (currentPage > 1) {
        currentPage--;
        displayStudents(currentDisplayList);
    }
}

// ==============================
// CLEAR FORM
// ==============================
function clearForm() {
    document.getElementById("studentId").value = "";
    document.getElementById("studentName").value = "";
    document.getElementById("age").value = "";
    document.getElementById("course").value = "";
    document.getElementById("marks").value = "";

    editStudentId = null;

    document.getElementById("submitBtn").innerText = "Add Student";
}

// ==============================
// PRINT STUDENTS
// ==============================
function printStudents() {
    window.print();
}

// ==============================
// ADMIN LOGIN
// ==============================
async function login() {
    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;

    if (username === "admin" && password === "12345") {
        document.getElementById("loginPage").style.display = "none";
        document.getElementById("dashboardPage").style.display = "block";

        await loadStudents();
    } else {
        alert("Invalid Username or Password");
    }
}

// ==============================
// ADMIN LOGOUT
// ==============================
function logout() {
    document.getElementById("dashboardPage").style.display = "none";
    document.getElementById("loginPage").style.display = "block";

    document.getElementById("username").value = "";
    document.getElementById("password").value = "";
}

// ==============================
// PERFORMANCE CHART
// ==============================
let performanceChart;

function displayPerformanceChart() {
    const ctx = document.getElementById("performanceChart");

    if (!ctx || typeof Chart === "undefined") return;

    if (performanceChart) {
        performanceChart.destroy();
    }

    performanceChart = new Chart(ctx, {
        type: "bar",
        data: {
            labels: students.map(student => student.name),
            datasets: [{
                label: "Student Marks",
                data: students.map(student => student.marks),
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            scales: {
                y: {
                    beginAtZero: true,
                    max: 100
                }
            }
        }
    });
}

// ==============================
// ATTENDANCE: STUDENT DROPDOWN
// ==============================
function loadAttendanceStudents() {
    const select = document.getElementById("attendanceStudent");

    if (!select) return;

    select.innerHTML = '<option value="">Select Student</option>';

    students.forEach(student => {
        const option = document.createElement("option");

        option.value = student.id;
        option.textContent = student.id + " - " + student.name;

        select.appendChild(option);
    });
}

// ==============================
// SET TODAY'S DATE
// ==============================
function setAttendanceDate() {
    const dateInput = document.getElementById("attendanceDate");

    if (!dateInput) return;

    const today = new Date();

    dateInput.value = new Date(
        today.getTime() - today.getTimezoneOffset() * 60000
    ).toISOString().split("T")[0];
}

// ==============================
// MARK ATTENDANCE
// ==============================
async function markAttendance() {
    const studentId = document.getElementById("attendanceStudent").value;
    const date = document.getElementById("attendanceDate").value;
    const status = document.getElementById("attendanceStatus").value;

    if (!studentId || !date || !status) {
        alert("Please select all attendance details");
        return;
    }

    try {
        const response = await fetch(`${API_URL}/addAttendance`, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: new URLSearchParams({
                student_id: studentId,
                attendance_date: date,
                status: status
            }).toString()
        });

        const result = await response.text();

        console.log("Attendance Response:", result);

        if (!response.ok || !result.includes("Successfully")) {
            throw new Error(result || "Unable to save attendance");
        }

        alert("Attendance saved successfully!");

        await loadAttendance();

    } catch (error) {
        console.error("Attendance Error:", error);
        alert("Attendance save failed: " + error.message);
    }
}

// ==============================
// LOAD ATTENDANCE
// ==============================
async function loadAttendance() {
    try {
        const response = await fetch(`${API_URL}/attendance`);

        if (!response.ok) {
            throw new Error("Unable to load attendance");
        }

        const attendance = await response.json();

        displayAttendance(attendance);

    } catch (error) {
        console.error("Attendance Loading Error:", error);
    }
}

// ==============================
// DISPLAY ATTENDANCE
// ==============================
function displayAttendance(attendance) {
    const table = document.getElementById("attendanceList");

    if (!table) return;

    table.innerHTML = "";

    attendance.forEach(record => {
        const row = table.insertRow();

        row.insertCell(0).innerText = record.attendance_id;
        row.insertCell(1).innerText = record.student_name;
        row.insertCell(2).innerText = record.attendance_date;

        const statusCell = row.insertCell(3);

        statusCell.innerText = record.status;
        statusCell.style.color =
            record.status === "Present" ? "green" : "red";
    });
}

// ==============================
// PAGE INITIALIZATION
// ==============================
window.addEventListener("load", function () {
    document.getElementById("loginPage").style.display = "block";
    document.getElementById("dashboardPage").style.display = "none";

    setAttendanceDate();
});
