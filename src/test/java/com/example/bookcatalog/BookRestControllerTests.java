package com.example.bookcatalog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests of the REST API. Every test runs in a transaction that is rolled back,
 * so the sample data (7 books) is the same for each test.
 */
@SpringBootTest
@Transactional
public class BookRestControllerTests {

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private BookRepository repository;

	private MockMvc mvc;

	private Long solarisId;

	@BeforeEach
	public void setup() {
		this.mvc = MockMvcBuilders.webAppContextSetup(this.context).build();
		this.solarisId = repository.findByTitleContainingIgnoreCase("Solaris").get(0).getId();
	}

	@Test
	public void getAllBooksReturns200AndAllBooks() throws Exception {
		mvc.perform(get("/api/books"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize((int) repository.count())));
	}

	@Test
	public void getBookByIdReturnsTheBook() throws Exception {
		mvc.perform(get("/api/books/" + solarisId))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.title").value("Solaris"))
			.andExpect(jsonPath("$.author").value("Stanislaw Lem"));
	}

	@Test
	public void getMissingBookReturns404() throws Exception {
		mvc.perform(get("/api/books/999999"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.status").value(404))
			.andExpect(jsonPath("$.message").value("Book with id 999999 was not found"));
	}

	@Test
	public void invalidIdReturns400() throws Exception {
		mvc.perform(get("/api/books/abc"))
			.andExpect(status().isBadRequest());
	}

	@Test
	public void filterByTitleIsCaseInsensitive() throws Exception {
		mvc.perform(get("/api/books").param("title", "QUO"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[0].title").value("Quo Vadis"));
	}

	@Test
	public void filterByAuthorReturnsOnlyMatchingBooks() throws Exception {
		mvc.perform(get("/api/books").param("author", "wicz"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(2)))
			.andExpect(jsonPath("$[*].author", everyItem(containsStringIgnoringCase("wicz"))));
	}

	@Test
	public void createBookReturns201WithLocation() throws Exception {
		String json = """
				{"title": "Dune", "author": "Frank Herbert", "genre": "Science Fiction", "publicationYear": 1965}
				""";
		mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content(json))
			.andExpect(status().isCreated())
			.andExpect(header().string("Location", endsWith("/api/books/" + latestId())))
			.andExpect(jsonPath("$.id").isNumber())
			.andExpect(jsonPath("$.title").value("Dune"));
	}

	@Test
	public void createBookWithoutTitleReturns400() throws Exception {
		String json = """
				{"title": "", "author": "Frank Herbert", "publicationYear": 1965}
				""";
		mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content(json))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fieldErrors.title").value("Title is required"));
	}

	@Test
	public void brokenJsonReturns400() throws Exception {
		mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content("{\"title\": "))
			.andExpect(status().isBadRequest());
	}

	@Test
	public void updateBookReturns200AndChangesData() throws Exception {
		String json = """
				{"title": "Solaris (new edition)", "author": "Stanislaw Lem", "genre": "Science Fiction", "publicationYear": 2021}
				""";
		mvc.perform(put("/api/books/" + solarisId).contentType(MediaType.APPLICATION_JSON).content(json))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.title").value("Solaris (new edition)"))
			.andExpect(jsonPath("$.publicationYear").value(2021));
	}

	@Test
	public void updateMissingBookReturns404() throws Exception {
		String json = """
				{"title": "X", "author": "Y"}
				""";
		mvc.perform(put("/api/books/999999").contentType(MediaType.APPLICATION_JSON).content(json))
			.andExpect(status().isNotFound());
	}

	@Test
	public void deleteBookReturns204AndBookIsGone() throws Exception {
		mvc.perform(delete("/api/books/" + solarisId))
			.andExpect(status().isNoContent());
		mvc.perform(get("/api/books/" + solarisId))
			.andExpect(status().isNotFound());
	}

	@Test
	public void deleteMissingBookReturns404() throws Exception {
		mvc.perform(delete("/api/books/999999"))
			.andExpect(status().isNotFound());
	}

	@Test
	public void infoEndpointReturnsStudentId() throws Exception {
		mvc.perform(get("/api/info"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.studentId").value("79731"))
			.andExpect(jsonPath("$.applicationName").value("Book Catalog REST"))
			.andExpect(jsonPath("$.version").value("1.0.0"));
	}

	@Test
	public void openApiDocumentationIsAvailable() throws Exception {
		mvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.paths['/api/books/{id}']").exists());
	}

	private Long latestId() {
		return repository.findAll().stream().mapToLong(Book::getId).max().orElseThrow();
	}

}
