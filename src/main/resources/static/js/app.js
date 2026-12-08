

// Pagination variables
let currentPage = 0;
let pageSize = 10;
let totalPages = 0;



let currentMemberPage = 0;
let memberPageSize = 10;
let totalMemberPages = 0;

// 1. Login functionality
async function loginUser(event) {
    event.preventDefault();

    let username = document.getElementById("username").value;
    let password = document.getElementById("password").value;

    try {
        const response = await fetch("/api/auth/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                username: username,
                password: password
            })
        });

        const data = await response.json();

        if (!response.ok) {
            alert(data.message || "Login failed");
            return;
        }

        sessionStorage.setItem("token", data.token);
        sessionStorage.setItem("tokenType", data.tokenType);
        sessionStorage.setItem("username", data.username);
        sessionStorage.setItem("role", data.role);
        sessionStorage.setItem("memberId", data.memberId);

        alert("Login successful!");
        window.location.href = "/dashboard.html";

    } catch (error) {
        console.error(error);
        alert("Something went wrong!");
    }
}


// 2. Dashboard functionality
document.addEventListener("DOMContentLoaded", function() {

    if (window.location.pathname === "/dashboard.html") {

        let token = sessionStorage.getItem("token");

        if (!token) {
            window.location.href = "/login.html";
            return;
        }

        let username = sessionStorage.getItem("username");

        document.getElementById("welcomeUser").innerText =
            "Welcome, " + username;

        loadBooks();
    }

});


// 3. Logout functionality
function logoutUser() {

    sessionStorage.clear();

    window.location.href = "/login.html";
}


// 4. Load all books

async function loadBooks() {

    let token = sessionStorage.getItem("token");

    try {

        const response = await fetch(
            `/api/books?page=${currentPage}&size=${pageSize}`,
            {
                method: "GET",
                headers: {
                    "Authorization": "Bearer " + token
                }
            }
        );

        const data = await response.json();

        if (!response.ok) {
            alert("Failed to load books");
            return;
        }

        let books = data.content;

        // Store total pages
        totalPages = data.totalPages;

        let container = document.getElementById("booksContainer");

        container.innerHTML = "";

        books.forEach(book => {

            container.innerHTML += `
                <div class="book-card">
                    <h3>${book.title}</h3>
                    <p>ISBN: ${book.isbn}</p>
                    <p>Category: ${book.category?.name || "N/A"}</p>
                    <p>Total Copies: ${book.totalCopies}</p>
                    <p>Available Copies: ${book.availableCopies}</p>

                    <button onclick="editBook(${book.id})">Edit</button>

                    <button onclick="deleteBook(${book.id})">Delete</button>
                </div>
            `;
        });

        // Display current page information
        document.getElementById("pageInfo").innerText =
            `Page ${currentPage + 1} of ${totalPages}`;

    } catch (error) {

        console.error(error);
        alert("Something went wrong while loading books");

    }
}



// 5. Search books
async function searchBooks() {

    let title = document.getElementById("searchTitle").value;
    let token = sessionStorage.getItem("token");

    try {
        const response = await fetch(
            "/api/books?title=" + encodeURIComponent(title) + "&page=0&size=10",
            {
                method: "GET",
                headers: {
                    "Authorization": "Bearer " + token
                }
            }
        );

        const data = await response.json();

        if (!response.ok) {
            alert("Search failed");
            return;
        }

        let books = data.content;
        let container = document.getElementById("booksContainer");

        container.innerHTML = "";

        if (books.length === 0) {
            container.innerHTML = "<p>No books found.</p>";
            return;
        }

        books.forEach(book => {

            container.innerHTML += `
                <div class="book-card">
                    <h3>${book.title}</h3>
                    <p>ISBN: ${book.isbn}</p>
                    <p>Category: ${book.category?.name || "N/A"}</p>
                    <p>Total Copies: ${book.totalCopies}</p>
                    <p>Available Copies: ${book.availableCopies}</p>

                    <button onclick="editBook(${book.id})">
                        Edit
                    </button>
					
					<button onclick="deleteBook(${book.id})">
					    Delete
					</button>
                </div>
            `;
        });

    } catch (error) {
        console.error(error);
        alert("Something went wrong!");
    }
}


// 6. Add new book
async function addBook(event) {

    event.preventDefault();

    let title = document.getElementById("bookTitle").value;
    let isbn = document.getElementById("bookIsbn").value;
    let categoryId = Number(document.getElementById("categoryId").value);

    let authorIds = document.getElementById("authorIds").value
        .split(",")
        .map(id => Number(id.trim()));

    let totalCopies = Number(document.getElementById("totalCopies").value);

    let token = sessionStorage.getItem("token");

    try {
        const response = await fetch("/api/books", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },
            body: JSON.stringify({
                title: title,
                isbn: isbn,
                categoryId: categoryId,
                authorIds: authorIds,
                totalCopies: totalCopies
            })
        });

        const data = await response.json();

        if (!response.ok) {
            alert(data.message || "Failed to add book");
            return;
        }

        alert("Book added successfully!");

        document.getElementById("addBookForm").reset();

        loadBooks();

    } catch (error) {
        console.error(error);
        alert("Something went wrong!");
    }
}

// 7. Edit book

// 7. Edit book
async function editBook(id) {

    let token = sessionStorage.getItem("token");

    try {

        // Get existing book details
        const response = await fetch("/api/books/" + id, {
            method: "GET",
            headers: {
                "Authorization": "Bearer " + token
            }
        });

        const book = await response.json();

        if (!response.ok) {
            alert("Failed to get book details");
            return;
        }

        // Get updated details
        let title = prompt("Enter Book Title:", book.title);
        if (title === null) return;

        let isbn = prompt("Enter ISBN:", book.isbn);
        if (isbn === null) return;

        let categoryId = prompt(
            "Enter Category ID:",
            book.category?.id || ""
        );
        if (categoryId === null) return;

        let authorIds = prompt(
            "Enter Author IDs (comma separated):",
            (book.authors || []).map(author => author.id).join(",")
        );
        if (authorIds === null) return;

        let totalCopies = prompt(
            "Enter Total Copies:",
            book.totalCopies
        );
        if (totalCopies === null) return;

        // Send updated details to backend
        const updateResponse = await fetch("/api/books/" + id, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },
            body: JSON.stringify({
                title: title,
                isbn: isbn,
                categoryId: Number(categoryId),
                authorIds: authorIds.split(",").map(id => Number(id.trim())),
                totalCopies: Number(totalCopies)
            })
        });

        const result = await updateResponse.json();

        if (!updateResponse.ok) {
            alert(result.message || "Failed to update book");
            return;
        }

        alert("Book updated successfully!");

        loadBooks();

    } catch (error) {
        console.error(error);
        alert("Something went wrong!");
    }
}


// 8. Delete book
async function deleteBook(id) {

    let token = sessionStorage.getItem("token");

    // Ask for confirmation
    let confirmDelete = confirm(
        "Are you sure you want to delete this book?"
    );

    if (!confirmDelete) {
        return;
    }

    try {

        const response = await fetch("/api/books/" + id, {
            method: "DELETE",
            headers: {
                "Authorization": "Bearer " + token
            }
        });

        if (!response.ok) {
            alert("Failed to delete book");
            return;
        }

        alert("Book deleted successfully!");

        // Refresh book list
        loadBooks();

    } catch (error) {
        console.error(error);
        alert("Something went wrong!");
    }
}


// 8. Delete book
async function deleteBook(id) {

    let token = sessionStorage.getItem("token");

    // Ask for confirmation
    let confirmDelete = confirm(
        "Are you sure you want to delete this book?"
    );

    if (!confirmDelete) {
        return;
    }

    try {

        const response = await fetch("/api/books/" + id, {
            method: "DELETE",
            headers: {
                "Authorization": "Bearer " + token
            }
        });

        if (!response.ok) {
            alert("Failed to delete book");
            return;
        }

        alert("Book deleted successfully!");

        // Refresh book list
        loadBooks();

    } catch (error) {
        console.error(error);
        alert("Something went wrong!");
    }
}



// 9. Next page
function nextPage() {

    if (currentPage < totalPages - 1) {

        currentPage++;

        loadBooks();
    }
}


// 10. Previous page
function previousPage() {

    if (currentPage > 0) {

        currentPage--;

        loadBooks();
    }
}



// 11. Add Category
async function addCategory(event) {

    event.preventDefault();

    let name = document.getElementById("categoryName").value;

    let token = sessionStorage.getItem("token");

    try {

        const response = await fetch("/api/categories", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },
            body: JSON.stringify({
                name: name
            })
        });

        const data = await response.json();

        if (!response.ok) {
            alert(data.message || "Failed to add category");
            return;
        }

        alert("Category added successfully!");

        document.getElementById("addCategoryForm").reset();

        loadCategories();

    } catch (error) {

        console.error(error);
        alert("Something went wrong!");

    }
}



// 12. Load all Categories
// Load all Categories
async function loadCategories() {

    let token = sessionStorage.getItem("token");

    try {
        const response = await fetch("/api/categories", {
            method: "GET",
            headers: {
                "Authorization": "Bearer " + token
            }
        });

        const data = await response.json();

        if (!response.ok) {
            alert("Failed to load categories");
            return;
        }

        let container = document.getElementById("categoriesContainer");
        container.innerHTML = "";

        if (data.length === 0) {
            container.innerHTML = "<p>No categories found.</p>";
            return;
        }

        data.forEach(category => {

            container.innerHTML += `
                <div class="category-card">
				<h3>${category.name}</h3>
				<p>Category ID: ${category.id}</p>

                    <button onclick="editCategory(${category.id}, '${category.name.replace(/'/g, "\\'")}')">
                        Edit
                    </button>

                    <button onclick="deleteCategory(${category.id})">
                        Delete
                    </button>
                </div>
            `;
        });

    } catch (error) {
        console.error(error);
        alert("Something went wrong while loading categories!");
    }
}


// Edit Category
async function editCategory(id, oldName) {

    let newName = prompt("Enter updated category name:", oldName);

    if (newName === null || newName.trim() === "") {
        return;
    }

    let token = sessionStorage.getItem("token");

    try {
        const response = await fetch(`/api/categories/${id}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },
            body: JSON.stringify({
                name: newName.trim()
            })
        });

        if (!response.ok) {
            const data = await response.json();
            alert(data.message || "Failed to update category");
            return;
        }

        alert("Category updated successfully!");

        loadCategories();

    } catch (error) {
        console.error(error);
        alert("Something went wrong while updating category!");
    }
}


// Delete Category
async function deleteCategory(id) {

    let confirmDelete = confirm("Are you sure you want to delete this category?");

    if (!confirmDelete) {
        return;
    }

    let token = sessionStorage.getItem("token");

    try {
        const response = await fetch(`/api/categories/${id}`, {
            method: "DELETE",
            headers: {
                "Authorization": "Bearer " + token
            }
        });

        if (!response.ok) {
            const data = await response.json();
            alert(data.message || "Failed to delete category");
            return;
        }

        alert("Category deleted successfully!");

        loadCategories();

    } catch (error) {
        console.error(error);
        alert("Something went wrong while deleting category!");
    }
}

// Add Author
async function addAuthor(event) {

    event.preventDefault();

    let name = document.getElementById("authorName").value;
    let token = sessionStorage.getItem("token");

    try {

        const response = await fetch("/api/authors", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },
            body: JSON.stringify({
                name: name.trim()
            })
        });

        const data = await response.json();

        if (!response.ok) {
            alert(data.message || "Failed to add author");
            return;
        }

        alert("Author added successfully!");

        document.getElementById("addAuthorForm").reset();

        loadAuthors();

    } catch (error) {

        console.error(error);
        alert("Something went wrong while adding author!");

    }
}

// Load all Authors
async function loadAuthors() {

    let token = sessionStorage.getItem("token");

    try {

        const response = await fetch("/api/authors", {
            method: "GET",
            headers: {
                "Authorization": "Bearer " + token
            }
        });

        const data = await response.json();

        if (!response.ok) {
            alert("Failed to load authors");
            return;
        }

        let container = document.getElementById("authorsContainer");
        container.innerHTML = "";

        if (data.length === 0) {
            container.innerHTML = "<p>No authors found.</p>";
            return;
        }

        data.forEach(author => {

            container.innerHTML += `
                <div class="author-card">
				<h3>${author.name}</h3>
				<p>Author ID: ${author.id}</p>

                    <button onclick="editAuthor(${author.id}, '${author.name.replace(/'/g, "\\'")}')">
                        Edit
                    </button>

                    <button onclick="deleteAuthor(${author.id})">
                        Delete
                    </button>
                </div>
            `;

        });

    } catch (error) {

        console.error(error);
        alert("Something went wrong while loading authors!");

    }
}


// Edit Author
async function editAuthor(id, oldName) {

    let newName = prompt("Enter updated author name:", oldName);

    if (newName === null || newName.trim() === "") {
        return;
    }

    let token = sessionStorage.getItem("token");

    try {

        const response = await fetch(`/api/authors/${id}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },
            body: JSON.stringify({
                name: newName.trim()
            })
        });

        if (!response.ok) {
            const data = await response.json();
            alert(data.message || "Failed to update author");
            return;
        }

        alert("Author updated successfully!");

        loadAuthors();

    } catch (error) {

        console.error(error);
        alert("Something went wrong while updating author!");

    }
}

// Delete Author
async function deleteAuthor(id) {

    let confirmDelete = confirm("Are you sure you want to delete this author?");

    if (!confirmDelete) {
        return;
    }

    let token = sessionStorage.getItem("token");

    try {

        const response = await fetch(`/api/authors/${id}`, {
            method: "DELETE",
            headers: {
                "Authorization": "Bearer " + token
            }
        });

        if (!response.ok) {
            const data = await response.json();
            alert(data.message || "Failed to delete author");
            return;
        }

        alert("Author deleted successfully!");

        loadAuthors();

    } catch (error) {

        console.error(error);
        alert("Something went wrong while deleting author!");

    }
}


// Load all Members
async function loadMembers() {

    let token = sessionStorage.getItem("token");

    try {

        const response = await fetch(
            `/api/members?page=${currentMemberPage}&size=${memberPageSize}`,
            {
                method: "GET",
                headers: {
                    "Authorization": "Bearer " + token
                }
            }
        );

        const data = await response.json();

        if (!response.ok) {
            alert("Failed to load members");
            return;
        }

        let container = document.getElementById("membersContainer");

        container.innerHTML = "";

        totalMemberPages = data.totalPages;

        if (data.content.length === 0) {
            container.innerHTML = "<p>No members found.</p>";
        }

        data.content.forEach(member => {

			container.innerHTML += `
			    <div class="member-card">
			        <h3>${member.name}</h3>

			        <p>Email: ${member.email}</p>
			        <p>Phone: ${member.phone || "Not provided"}</p>
			        <p>Status: ${member.status}</p>

			        <button onclick="viewMember(${member.id})">
			            View Details
			        </button>
					
					<button onclick="editMember(${member.id}, '${member.name}', '${member.email}', '${member.phone || ""}')">
					    Edit
					</button>
					
					<button onclick="toggleMemberStatus(${member.id}, '${member.status}')">
					    ${member.status === "ACTIVE" ? "Block Member" : "Activate Member"}
					</button>
			    </div>
			`;

        });

        document.getElementById("memberPageInfo").innerText =
            `Page ${currentMemberPage + 1} of ${totalMemberPages}`;

    } catch (error) {

        console.error(error);
        alert("Something went wrong while loading members!");

    }
}

// Search Members
async function searchMembers() {

    let name = document.getElementById("searchMemberName").value.trim();

    let token = sessionStorage.getItem("token");

    currentMemberPage = 0;

    try {

        const response = await fetch(
            `/api/members?name=${encodeURIComponent(name)}&page=${currentMemberPage}&size=${memberPageSize}`,
            {
                method: "GET",
                headers: {
                    "Authorization": "Bearer " + token
                }
            }
        );

        const data = await response.json();

        if (!response.ok) {
            alert("Failed to search members");
            return;
        }

        let container = document.getElementById("membersContainer");

        container.innerHTML = "";

        totalMemberPages = data.totalPages;

        if (data.content.length === 0) {
            container.innerHTML = "<p>No members found.</p>";
        }

        data.content.forEach(member => {

			container.innerHTML += `
			    <div class="member-card">
			        <h3>${member.name}</h3>

			        <p>Email: ${member.email}</p>
			        <p>Phone: ${member.phone || "Not provided"}</p>
			        <p>Status: ${member.status}</p>

					<button onclick="editMember(${member.id}, '${member.name}', '${member.email}', '${member.phone || ""}')">
					    Edit
					</button>
					
					<button onclick="toggleMemberStatus(${member.id}, '${member.status}')">
					    ${member.status === "ACTIVE" ? "Block Member" : "Activate Member"}
					</button>
			    </div>
			`;

        });

        document.getElementById("memberPageInfo").innerText =
            `Page ${currentMemberPage + 1} of ${totalMemberPages}`;

    } catch (error) {

        console.error(error);
        alert("Something went wrong while searching members!");

    }
}

// Next Member Page
function nextMemberPage() {

    if (currentMemberPage < totalMemberPages - 1) {

        currentMemberPage++;

        if (document.getElementById("searchMemberName").value.trim() !== "") {
            searchMembers();
        } else {
            loadMembers();
        }
    }
}


// Previous Member Page
function previousMemberPage() {

    if (currentMemberPage > 0) {

        currentMemberPage--;

        if (document.getElementById("searchMemberName").value.trim() !== "") {
            searchMembers();
        } else {
            loadMembers();
        }
    }
}

// View Member Details
async function viewMember(id) {

    let token = sessionStorage.getItem("token");

    try {

        const response = await fetch(`/api/members/${id}`, {
            method: "GET",
            headers: {
                "Authorization": "Bearer " + token
            }
        });

        const member = await response.json();

        if (!response.ok) {
            alert("Failed to load member details");
            return;
        }

        alert(
            "Member Details\n\n" +
            "ID: " + member.id + "\n" +
            "Name: " + member.name + "\n" +
            "Email: " + member.email + "\n" +
            "Phone: " + (member.phone || "Not provided") + "\n" +
            "Membership Date: " + member.membershipDate + "\n" +
            "Status: " + member.status
        );

    } catch (error) {

        console.error(error);
        alert("Something went wrong while loading member details!");

    }
}


// Edit button to the backend API

async function editMember(id, oldName, oldEmail, oldPhone) {

    let newName = prompt("Enter member name:", oldName);
    if (newName === null) return;

    let newEmail = prompt("Enter member email:", oldEmail);
    if (newEmail === null) return;

    let newPhone = prompt("Enter member phone:", oldPhone);
    if (newPhone === null) return;

    if (newName.trim() === "" || newEmail.trim() === "") {
        alert("Name and email are required!");
        return;
    }

    let token = sessionStorage.getItem("token");

    try {
        const response = await fetch(`/api/members/${id}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },
            body: JSON.stringify({
                name: newName.trim(),
                email: newEmail.trim(),
                phone: newPhone.trim() || null
            })
        });

        if (!response.ok) {
            const error = await response.json();
            alert(error.message || "Failed to update member!");
            return;
        }

        alert("Member updated successfully!");

        if (document.getElementById("searchMemberName").value.trim() !== "") {
            searchMembers();
        } else {
            loadMembers();
        }

    } catch (error) {
        console.error(error);
        alert("Something went wrong while updating member!");
    }
}



// toggleMemberStatus()

async function toggleMemberStatus(id, currentStatus) {

    let newStatus = currentStatus === "ACTIVE" ? "BLOCKED" : "ACTIVE";

    let message = newStatus === "BLOCKED"
        ? "Are you sure you want to block this member?"
        : "Are you sure you want to activate this member?";

    if (!confirm(message)) {
        return;
    }

    let token = sessionStorage.getItem("token");

    try {
        const response = await fetch(`/api/members/${id}/status`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },
            body: JSON.stringify({
                status: newStatus
            })
        });

        if (!response.ok) {
            const error = await response.json();
            alert(error.message || "Failed to update member status!");
            return;
        }

        alert(`Member status changed to ${newStatus}!`);

        if (document.getElementById("searchMemberName").value.trim() !== "") {
            searchMembers();
        } else {
            loadMembers();
        }

    } catch (error) {
        console.error(error);
        alert("Something went wrong while updating member status!");
    }
}



// Issue book


async function issueBook(event) {

    event.preventDefault();

    let memberId = document.getElementById("borrowMemberId").value;
    let bookId = document.getElementById("borrowBookId").value;

    let token = sessionStorage.getItem("token");

    try {
        const response = await fetch("/api/borrow", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": "Bearer " + token
            },
            body: JSON.stringify({
                memberId: Number(memberId),
                bookId: Number(bookId)
            })
        });

        const data = await response.json();

        if (!response.ok) {
            alert(data.message || "Failed to issue book!");
            return;
        }

        alert(
            "Book issued successfully!\n\n" +
            "Borrow ID: " + data.id + "\n" +
            "Member: " + data.memberName + "\n" +
            "Book: " + data.bookTitle + "\n" +
            "Due Date: " + data.dueDate
        );

        document.getElementById("issueBookForm").reset();

    } catch (error) {
        console.error(error);
        alert("Something went wrong while issuing the book!");
    }
}


// Load Member

async function loadMembersForBorrow() {

    let token = sessionStorage.getItem("token");

    try {
        const response = await fetch("/api/members?page=0&size=50", {
            headers: {
                "Authorization": "Bearer " + token
            }
        });

        const data = await response.json();

        if (!response.ok) {
            alert("Failed to load members!");
            return;
        }

        let dropdown = document.getElementById("borrowMemberId");

        dropdown.innerHTML = '<option value="">Select Member</option>';

        data.content.forEach(member => {

            if (member.status === "ACTIVE") {
                dropdown.innerHTML += `
                    <option value="${member.id}">
                        ${member.name} (ID: ${member.id})
                    </option>
                `;
            }

        });

    } catch (error) {
        console.error(error);
        alert("Error loading members!");
    }
}



//Load Books

async function loadBooksForBorrow() {

    let token = sessionStorage.getItem("token");

    try {
        const response = await fetch("/api/books?page=0&size=50", {
            headers: {
                "Authorization": "Bearer " + token
            }
        });

        const data = await response.json();

        if (!response.ok) {
            alert("Failed to load books!");
            return;
        }

        let dropdown = document.getElementById("borrowBookId");

        dropdown.innerHTML = '<option value="">Select Book</option>';

        data.content.forEach(book => {

            if (book.availableCopies > 0) {
                dropdown.innerHTML += `
                    <option value="${book.id}">
                        ${book.title} (ID: ${book.id})
                    </option>
                `;
            }

        });

    } catch (error) {
        console.error(error);
        alert("Error loading books!");
    }
}

loadMembersForBorrow();
loadBooksForBorrow();




// Borrowing Records

let currentBorrowPage = 0;
let borrowPageSize = 10;
let totalBorrowPages = 0;

let currentBorrowMode = "member";
let currentBorrowMemberId = null;


// Load Member Borrowing Records
async function loadMemberBorrowings() {

    let memberId = document.getElementById("searchBorrowMemberId").value;

    if (!memberId) {
        alert("Please enter a Member ID!");
        return;
    }

    currentBorrowMode = "member";
    currentBorrowMemberId = memberId;

    let token = sessionStorage.getItem("token");

    try {
        const response = await fetch(
            `/api/borrow/member/${memberId}?page=${currentBorrowPage}&size=${borrowPageSize}`,
            {
				headers: {
				    "Authorization": `Bearer ${sessionStorage.getItem("token")}`
				}
            }
        );

        const data = await response.json();

        if (!response.ok) {
            alert("Failed to load borrowing records!");
            return;
        }

        let container = document.getElementById("borrowingsContainer");
        container.innerHTML = "";

        totalBorrowPages = data.totalPages;

        if (data.content.length === 0) {
            container.innerHTML = "<p>No borrowing records found.</p>";
        }

        data.content.forEach(borrow => {
            container.innerHTML += `
                <div class="borrow-card">
                    <h3>${borrow.bookTitle}</h3>
                    <p>Borrow ID: ${borrow.id}</p>
                    <p>Member: ${borrow.memberName}</p>
                    <p>Book ID: ${borrow.bookId}</p>
                    <p>Issue Date: ${borrow.issueDate}</p>
                    <p>Due Date: ${borrow.dueDate}</p>
                    <p>Return Date: ${borrow.returnDate || "Not returned"}</p>
                    <p>Status: ${borrow.status}</p>
                    <p>Fine: ${borrow.fineAmount}</p>

                    ${borrow.returnDate === null ? `
                        <button onclick="returnBorrowedBook(${borrow.id})">
                            Return Book
                        </button>
                    ` : `
                        <p>Book Already Returned</p>
                    `}
                </div>
            `;
        });

        document.getElementById("borrowPageInfo").innerText =
            `Page ${currentBorrowPage + 1} of ${totalBorrowPages}`;

    } catch (error) {
        console.error(error);
        alert("Something went wrong while loading borrowing records!");
    }
}


// Return Book
async function returnBorrowedBook(id) {

    if (!confirm("Are you sure you want to return this book?")) {
        return;
    }

    let token = sessionStorage.getItem("token");

    try {
        const response = await fetch(`/api/borrow/${id}/return`, {
            method: "PUT",
            headers: {
                "Authorization": "Bearer " + token
            }
        });

        const data = await response.json();

        if (!response.ok) {
            alert(data.message || "Failed to return book!");
            return;
        }

        alert("Book returned successfully!");

        if (currentBorrowMode === "member") {
            loadMemberBorrowings();
        } else {
            loadOverdueBorrowingsPage();
        }

    } catch (error) {
        console.error(error);
        alert("Something went wrong while returning the book!");
    }
}


// Load Overdue Borrowing Records
async function loadOverdueBorrowings() {

    currentBorrowPage = 0;
    currentBorrowMode = "overdue";

    let token = sessionStorage.getItem("token");

    try {
        const response = await fetch(
            `/api/borrow/overdue?page=${currentBorrowPage}&size=${borrowPageSize}`,
            {
                headers: {
                    "Authorization": "Bearer " + token
                }
            }
        );

        const data = await response.json();

        if (!response.ok) {
            alert("Failed to load overdue books!");
            return;
        }

        displayOverdueBorrowings(data);

    } catch (error) {
        console.error(error);
        alert("Something went wrong while loading overdue books!");
    }
}


// Load Overdue Records for Next and Previous Pages
async function loadOverdueBorrowingsPage() {

    let token = sessionStorage.getItem("token");

    try {
        const response = await fetch(
            `/api/borrow/overdue?page=${currentBorrowPage}&size=${borrowPageSize}`,
            {
                headers: {
                    "Authorization": "Bearer " + token
                }
            }
        );

        const data = await response.json();

        if (!response.ok) {
            alert("Failed to load overdue books!");
            return;
        }

        displayOverdueBorrowings(data);

    } catch (error) {
        console.error(error);
        alert("Error loading overdue records!");
    }
}


// Display Overdue Records
function displayOverdueBorrowings(data) {

    let container = document.getElementById("borrowingsContainer");
    container.innerHTML = "";

    totalBorrowPages = data.totalPages;

    if (data.content.length === 0) {
        container.innerHTML = "<p>No overdue books found.</p>";
    }

    data.content.forEach(borrow => {
        container.innerHTML += `
            <div class="borrow-card">
                <h3>${borrow.bookTitle}</h3>
                <p>Borrow ID: ${borrow.id}</p>
                <p>Member: ${borrow.memberName}</p>
                <p>Issue Date: ${borrow.issueDate}</p>
                <p>Due Date: ${borrow.dueDate}</p>
                <p>Status: ${borrow.status}</p>
                <p>Fine: ${borrow.fineAmount}</p>
                <p>Overdue</p>
            </div>
        `;
    });

    document.getElementById("borrowPageInfo").innerText =
        `Page ${currentBorrowPage + 1} of ${totalBorrowPages}`;
}


// Next Borrowing Page
function nextBorrowPage() {

    if (currentBorrowPage < totalBorrowPages - 1) {

        currentBorrowPage++;

        if (currentBorrowMode === "member") {
            loadMemberBorrowings();
        } else {
            loadOverdueBorrowingsPage();
        }
    }
}


// Previous Borrowing Page
function previousBorrowPage() {

    if (currentBorrowPage > 0) {

        currentBorrowPage--;

        if (currentBorrowMode === "member") {
            loadMemberBorrowings();
        } else {
            loadOverdueBorrowingsPage();
        }
    }
}
