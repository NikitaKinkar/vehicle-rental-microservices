package com.example.demo.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.client.BookingClient;
import com.example.demo.client.CustomerClient;
import com.example.demo.client.DriverClient;
import com.example.demo.client.FeedBackClient;
import com.example.demo.client.PaymentClient;
import com.example.demo.client.TripClient;
import com.example.demo.client.VehicleClient;
import com.example.demo.dto.BookingDto;
import com.example.demo.dto.CustomerDto;
import com.example.demo.dto.DriverDto;
import com.example.demo.dto.FeedBackDto;
import com.example.demo.dto.PaymentDto;
import com.example.demo.dto.TripDto;
import com.example.demo.dto.VehicleDto;
import com.example.demo.util.FeignErrorHelper;

import jakarta.servlet.http.HttpSession;

@Controller
public class WebController {

	private static final String SESSION_USER = "currentUser";

	private final CustomerClient customerClient;
	private final VehicleClient vehicleClient;
	private final DriverClient driverClient;
	private final BookingClient bookingClient;
	private final PaymentClient paymentClient;
	private final TripClient tripClient;
	private final FeedBackClient feedBackClient;

	public WebController(CustomerClient customerClient, VehicleClient vehicleClient,
			DriverClient driverClient, BookingClient bookingClient,
			PaymentClient paymentClient, TripClient tripClient,
			FeedBackClient feedBackClient) {
		this.customerClient = customerClient;
		this.vehicleClient = vehicleClient;
		this.driverClient = driverClient;
		this.bookingClient = bookingClient;
		this.paymentClient = paymentClient;
		this.tripClient = tripClient;
		this.feedBackClient = feedBackClient;
	}

	@ModelAttribute("currentUser")
	public CustomerDto currentUser(HttpSession session) {
		Object obj = session.getAttribute(SESSION_USER);
		return obj instanceof CustomerDto c ? c : null;
	}

	// ===================== ENTRY: LOGIN FIRST -> DASHBOARD =====================
	@GetMapping("/")
	public String root(HttpSession session) {
		if (currentUser(session) != null) {
			return "redirect:/dashboard";
		}
		return "redirect:/login";
	}

	@GetMapping("/login")
	public String loginPage(HttpSession session, Model model) {
		if (currentUser(session) != null) {
			return "redirect:/dashboard";
		}
		model.addAttribute("activeNav", "login");
		return "login";
	}

	@PostMapping("/login")
	public String doLogin(@RequestParam("email") String email,
			@RequestParam("mobile") int mobile,
			HttpSession session, RedirectAttributes ra) {
		try {
			List<CustomerDto> customers = customerClient.getAll();
			CustomerDto matched = customers.stream()
					.filter(c -> c.getEmail() != null && c.getEmail().equalsIgnoreCase(email.trim()))
					.filter(c -> c.getMobile() == mobile)
					.findFirst()
					.orElse(null);
			if (matched == null) {
				ra.addFlashAttribute("error", "Invalid email or mobile number. Please register if you are new.");
				return "redirect:/login";
			}
			session.setAttribute(SESSION_USER, matched);
			ra.addFlashAttribute("success", "Welcome back, " + matched.getName() + "!");
			return "redirect:/dashboard";
		} catch (Exception e) {
			ra.addFlashAttribute("error", "Unable to sign in right now. Please try again.");
			return "redirect:/login";
		}
	}

	@GetMapping("/register")
	public String registerPage(HttpSession session, Model model) {
		if (currentUser(session) != null) {
			return "redirect:/dashboard";
		}
		model.addAttribute("activeNav", "register");
		model.addAttribute("customerForm", new CustomerDto());
		return "register";
	}

	@PostMapping("/register")
	public String doRegister(@ModelAttribute CustomerDto form,
			HttpSession session, RedirectAttributes ra) {
		try {
			if (form.getName() == null || form.getName().isBlank()
					|| form.getEmail() == null || form.getEmail().isBlank()
					|| form.getMobile() <= 0) {
				ra.addFlashAttribute("error", "Please fill in your name, email, and a valid mobile number.");
				return "redirect:/register";
			}
			List<CustomerDto> existing = customerClient.getAll();
			boolean emailTaken = existing.stream()
					.anyMatch(c -> c.getEmail() != null && c.getEmail().equalsIgnoreCase(form.getEmail().trim()));
			if (emailTaken) {
				ra.addFlashAttribute("error", "This email is already registered. Please sign in.");
				return "redirect:/login";
			}
			form.setName(form.getName().trim());
			form.setEmail(form.getEmail().trim());
			CustomerDto created = customerClient.create(form);
			session.setAttribute(SESSION_USER, created);
			ra.addFlashAttribute("success", "Account created! Welcome to VehicleRental, " + created.getName() + ".");
			return "redirect:/dashboard";
		} catch (Exception e) {
			ra.addFlashAttribute("error", "Unable to create account right now. Please try again.");
			return "redirect:/register";
		}
	}

	@PostMapping("/logout")
	public String doLogout(HttpSession session, RedirectAttributes ra) {
		session.removeAttribute(SESSION_USER);
		ra.addFlashAttribute("success", "You have been signed out.");
		return "redirect:/login";
	}

	// ===================== DASHBOARD =====================
	@GetMapping("/dashboard")
	public String dashboard(HttpSession session, Model model) {
		if (currentUser(session) == null) {
			return "redirect:/login";
		}
		model.addAttribute("activeNav", "dashboard");
		List<VehicleDto> vehicles = safeList(vehicleClient::getAll);
		List<CustomerDto> customers = safeList(customerClient::getAll);
		List<DriverDto> drivers = safeList(driverClient::getAll);
		List<BookingDto> bookings = safeList(bookingClient::getAll);
		List<PaymentDto> payments = safeList(paymentClient::getAll);
		List<TripDto> trips = safeList(tripClient::getAll);
		List<FeedBackDto> feedbacks = safeList(feedBackClient::getAll);

		List<FeedBackDto> validFeedbacks = feedbacks.stream()
				.filter(f -> f.getRatingScores() >= 1 && f.getRatingScores() <= 5)
				.toList();
		double avgRating = validFeedbacks.isEmpty() ? 4.9
				: validFeedbacks.stream().mapToInt(FeedBackDto::getRatingScores).average().orElse(4.9);

		List<FeedBackDto> recentReviews = new ArrayList<>(validFeedbacks);
		Collections.reverse(recentReviews);

		model.addAttribute("featuredVehicles", vehicles.stream().limit(6).toList());
		model.addAttribute("vehicleCount", vehicles.size());
		model.addAttribute("customerCount", customers.size());
		model.addAttribute("driverCount", drivers.size());
		model.addAttribute("bookingCount", bookings.size());
		model.addAttribute("paymentCount", payments.size());
		model.addAttribute("tripCount", trips.size());
		model.addAttribute("avgRating", String.format("%.1f", avgRating));
		model.addAttribute("recentReviews", recentReviews.stream().limit(3).toList());
		model.addAttribute("customerMap", toMap(customers, CustomerDto::getId));
		return "index";
	}

	// ===================== FLEET SHOWROOM =====================
	@GetMapping("/fleet")
	public String fleet(@RequestParam(value = "type", required = false) String selectedType,
			@RequestParam(value = "q", required = false) String query,
			Model model) {
		model.addAttribute("activeNav", "fleet");
		List<VehicleDto> allVehicles = safeList(vehicleClient::getAll);

		Set<String> vehicleTypes = allVehicles.stream()
				.map(VehicleDto::getType)
				.filter(t -> t != null && !t.isBlank())
				.collect(Collectors.toCollection(LinkedHashSet::new));

		String typeFilter = (selectedType == null || selectedType.isBlank()) ? "ALL" : selectedType.trim();
		String qLower = (query == null) ? "" : query.trim().toLowerCase();

		List<VehicleDto> filtered = allVehicles.stream()
				.filter(v -> "ALL".equalsIgnoreCase(typeFilter)
						|| (v.getType() != null && v.getType().equalsIgnoreCase(typeFilter)))
				.filter(v -> qLower.isEmpty()
						|| contains(v.getVehiclename(), qLower)
						|| contains(v.getModel(), qLower)
						|| contains(v.getType(), qLower))
				.toList();

		model.addAttribute("vehicles", filtered);
		model.addAttribute("vehicleTypes", vehicleTypes);
		model.addAttribute("selectedType", typeFilter);
		model.addAttribute("searchQuery", query == null ? "" : query);
		return "fleet";
	}

	// ===================== BOOK A VEHICLE =====================
	@GetMapping("/book")
	public String bookPage(@RequestParam(value = "vehicleId", required = false) Integer vehicleId,
			@RequestParam(value = "days", required = false) Integer days,
			HttpSession session, Model model) {
		model.addAttribute("activeNav", "book");
		List<VehicleDto> vehicles = safeList(vehicleClient::getAll);
		List<CustomerDto> customers = safeList(customerClient::getAll);

		int safeDays = (days != null && days > 0) ? days : 2;
		BookingDto form = new BookingDto();
		CustomerDto user = currentUser(session);
		if (user != null) {
			form.setCustomerId(user.getId());
		}
		VehicleDto selectedVehicle = null;
		if (vehicleId != null && vehicleId > 0) {
			form.setVehicleId(vehicleId);
			selectedVehicle = vehicles.stream().filter(v -> v.getId() == vehicleId).findFirst().orElse(null);
		}
		form.setDurationDays(String.valueOf(safeDays));
		form.setBookingDate(LocalDate.now());
		form.setStatus("CONFIRMED");

		int estimatedTotal = selectedVehicle != null ? selectedVehicle.getDailyfee() * safeDays : 0;

		model.addAttribute("bookingForm", form);
		model.addAttribute("selectedVehicle", selectedVehicle);
		model.addAttribute("estimatedTotal", estimatedTotal);
		model.addAttribute("safeDays", safeDays);
		model.addAttribute("vehicles", vehicles);
		model.addAttribute("customers", customers);
		return "book";
	}

	@PostMapping("/book")
	public String submitBooking(@RequestParam("vehicleId") int vehicleId,
			@RequestParam(value = "customerId", defaultValue = "0") int customerId,
			@RequestParam("durationDays") String durationDays,
			@RequestParam(value = "status", defaultValue = "CONFIRMED") String status,
			HttpSession session, RedirectAttributes ra) {
		try {
			CustomerDto user = currentUser(session);
			int resolvedCustomer = customerId > 0 ? customerId : (user != null ? user.getId() : 0);
			if (resolvedCustomer <= 0) {
				ra.addFlashAttribute("error", "Please select a customer account.");
				return "redirect:/book" + (vehicleId > 0 ? "?vehicleId=" + vehicleId : "");
			}
			String duration = (durationDays == null || durationDays.isBlank()) ? "1" : durationDays.trim();
			BookingDto req = new BookingDto();
			req.setVehicleId(vehicleId);
			req.setCustomerId(resolvedCustomer);
			req.setDurationDays(duration);
			req.setStatus(status);
			BookingDto saved = bookingClient.create(req);
			ra.addFlashAttribute("success", "Booking " + saved.getId() + " confirmed! Complete payment below.");
			return "redirect:/checkout?bookingId=" + saved.getId();
		} catch (Exception e) {
			ra.addFlashAttribute("error", FeignErrorHelper.extractMessage(e, "booking"));
			return "redirect:/book" + (vehicleId > 0 ? "?vehicleId=" + vehicleId : "");
		}
	}

	// ===================== PAYMENT CHECKOUT =====================
	@GetMapping("/checkout")
	public String checkoutPage(@RequestParam(value = "bookingId", required = false) Integer bookingId,
			HttpSession session, Model model) {
		model.addAttribute("activeNav", "payments");
		List<BookingDto> bookings = safeList(bookingClient::getAll);
		List<CustomerDto> customers = safeList(customerClient::getAll);
		List<VehicleDto> vehicles = safeList(vehicleClient::getAll);

		Map<Integer, CustomerDto> customerMap = toMap(customers, CustomerDto::getId);
		Map<Integer, VehicleDto> vehicleMap = toMap(vehicles, VehicleDto::getId);

		PaymentDto form = new PaymentDto();
		form.setPaymentDate(LocalDate.now());
		form.setStatus("PAID");

		BookingDto selectedBooking = null;
		int suggestedAmount = 0;
		if (bookingId != null && bookingId > 0) {
			selectedBooking = bookings.stream().filter(b -> b.getId() == bookingId).findFirst().orElse(null);
			if (selectedBooking != null) {
				VehicleDto v = vehicleMap.get(selectedBooking.getVehicleId());
				suggestedAmount = v != null ? v.getDailyfee() * parseDays(selectedBooking.getDurationDays()) : 0;
				form.setBookingId(selectedBooking.getId());
				form.setCustomerId(selectedBooking.getCustomerId());
				form.setAmount(suggestedAmount);
			}
		} else if (currentUser(session) != null) {
			form.setCustomerId(currentUser(session).getId());
		}

		model.addAttribute("paymentForm", form);
		model.addAttribute("selectedBooking", selectedBooking);
		model.addAttribute("suggestedAmount", suggestedAmount);
		model.addAttribute("bookings", bookings);
		model.addAttribute("customers", customers);
		model.addAttribute("customerMap", customerMap);
		model.addAttribute("vehicleMap", vehicleMap);
		return "checkout";
	}

	@PostMapping("/checkout")
	public String submitCheckout(@RequestParam("bookingId") int bookingId,
			@RequestParam("customerId") int customerId,
			@RequestParam("amount") int amount,
			@RequestParam(value = "status", defaultValue = "PAID") String status,
			RedirectAttributes ra) {
		try {
			if (amount <= 0) {
				ra.addFlashAttribute("error", "Payment amount must be greater than zero.");
				return "redirect:/checkout" + (bookingId > 0 ? "?bookingId=" + bookingId : "");
			}
			PaymentDto req = new PaymentDto();
			req.setCustomerId(customerId);
			req.setBookingId(bookingId);
			req.setStatus(status);
			req.setAmount(amount);
			paymentClient.create(req);
			ra.addFlashAttribute("success", "Payment of ₹" + amount + " recorded for Booking " + bookingId + "!");
			return "redirect:/my-bookings";
		} catch (Exception e) {
			ra.addFlashAttribute("error", FeignErrorHelper.extractMessage(e, "payment"));
			return "redirect:/checkout" + (bookingId > 0 ? "?bookingId=" + bookingId : "");
		}
	}

	// ===================== MY BOOKINGS & TRIPS =====================
	@GetMapping("/my-bookings")
	public String myBookings(HttpSession session, Model model) {
		model.addAttribute("activeNav", "bookings");
		CustomerDto user = currentUser(session);

		List<BookingDto> allBookings = safeList(bookingClient::getAll);
		List<PaymentDto> allPayments = safeList(paymentClient::getAll);
		List<VehicleDto> vehicles = safeList(vehicleClient::getAll);
		List<TripDto> trips = safeList(tripClient::getAll);
		List<DriverDto> drivers = safeList(driverClient::getAll);

		List<BookingDto> myBookings = user == null ? List.of()
				: allBookings.stream().filter(b -> b.getCustomerId() == user.getId()).toList();
		List<PaymentDto> myPayments = user == null ? List.of()
				: allPayments.stream().filter(p -> p.getCustomerId() == user.getId()).toList();
		Map<Integer, PaymentDto> paymentByBooking = new LinkedHashMap<>();
		for (PaymentDto p : myPayments) {
			paymentByBooking.put(p.getBookingId(), p);
		}

		model.addAttribute("myBookings", myBookings);
		model.addAttribute("myPayments", myPayments);
		model.addAttribute("paymentByBooking", paymentByBooking);
		model.addAttribute("trips", trips);
		model.addAttribute("vehicleMap", toMap(vehicles, VehicleDto::getId));
		model.addAttribute("driverMap", toMap(drivers, DriverDto::getId));
		return "my-bookings";
	}

	// ===================== REVIEWS =====================
	@GetMapping("/reviews")
	public String reviewsPage(HttpSession session, Model model) {
		model.addAttribute("activeNav", "reviews");
		List<FeedBackDto> feedbacks = safeList(feedBackClient::getAll);
		List<CustomerDto> customers = safeList(customerClient::getAll);
		List<BookingDto> bookings = safeList(bookingClient::getAll);
		List<TripDto> trips = safeList(tripClient::getAll);

		List<FeedBackDto> clean = feedbacks.stream()
				.filter(f -> f.getRatingScores() >= 1 && f.getRatingScores() <= 5)
				.toList();
		double avg = clean.isEmpty() ? 0.0
				: clean.stream().mapToInt(FeedBackDto::getRatingScores).average().orElse(0.0);
		Map<Integer, Long> starCounts = new LinkedHashMap<>();
		for (int s = 5; s >= 1; s--) {
			final int star = s;
			starCounts.put(star, clean.stream().filter(f -> f.getRatingScores() == star).count());
		}

		List<FeedBackDto> ordered = new ArrayList<>(clean);
		Collections.reverse(ordered);

		FeedBackDto form = new FeedBackDto();
		form.setRatingScores(5);
		CustomerDto user = currentUser(session);
		if (user != null) {
			form.setCustomerId(user.getId());
		}

		model.addAttribute("reviews", ordered);
		model.addAttribute("totalReviews", clean.size());
		model.addAttribute("avgRating", String.format("%.1f", avg));
		model.addAttribute("starCounts", starCounts);
		model.addAttribute("customers", customers);
		model.addAttribute("bookings", bookings);
		model.addAttribute("trips", trips);
		model.addAttribute("customerMap", toMap(customers, CustomerDto::getId));
		model.addAttribute("tripMap", toMap(trips, TripDto::getId));
		model.addAttribute("feedbackForm", form);
		return "reviews";
	}

	@PostMapping("/reviews")
	public String submitReview(@RequestParam("customerId") int customerId,
			@RequestParam("bookingId") int bookingId,
			@RequestParam("tripId") int tripId,
			@RequestParam("ratingScores") int ratingScores,
			@RequestParam("comments") String comments,
			RedirectAttributes ra) {
		try {
			if (ratingScores < 1 || ratingScores > 5) {
				ra.addFlashAttribute("error", "Please select a rating between 1 and 5 stars.");
				return "redirect:/reviews";
			}
			FeedBackDto req = new FeedBackDto();
			req.setCustomerId(customerId);
			req.setBookingId(bookingId);
			req.setTripId(tripId);
			req.setComments(comments);
			req.setRatingScores(ratingScores);
			feedBackClient.create(req);
			ra.addFlashAttribute("success", "Thank you! Your review has been published.");
		} catch (Exception e) {
			ra.addFlashAttribute("error", FeignErrorHelper.extractMessage(e, "review"));
		}
		return "redirect:/reviews";
	}

	// ===================== ADMIN CONSOLE (NO EUREKA / NO BACKEND HEALTH) =====================
	@GetMapping("/admin")
	public String admin(@RequestParam(value = "tab", defaultValue = "overview") String tab,
			@RequestParam(value = "editId", required = false) Integer editId,
			@RequestParam(value = "q", required = false) String query,
			Model model) {
		model.addAttribute("activeNav", "admin");
		model.addAttribute("tab", tab);
		String qLower = query == null ? "" : query.trim().toLowerCase();
		model.addAttribute("q", query == null ? "" : query);

		List<CustomerDto> allCustomers = safeList(customerClient::getAll);
		List<VehicleDto> allVehicles = safeList(vehicleClient::getAll);
		List<DriverDto> allDrivers = safeList(driverClient::getAll);
		List<BookingDto> allBookings = safeList(bookingClient::getAll);
		List<PaymentDto> allPayments = safeList(paymentClient::getAll);
		List<TripDto> allTrips = safeList(tripClient::getAll);
		List<FeedBackDto> allFeedbacks = safeList(feedBackClient::getAll);

		long revenue = allPayments.stream()
				.filter(p -> p.getStatus() != null && p.getStatus().toUpperCase().contains("PAID"))
				.mapToLong(PaymentDto::getAmount)
				.sum();

		// Full maps always preserved for relational name lookups
		model.addAttribute("customerMap", toMap(allCustomers, CustomerDto::getId));
		model.addAttribute("vehicleMap", toMap(allVehicles, VehicleDto::getId));
		model.addAttribute("driverMap", toMap(allDrivers, DriverDto::getId));
		model.addAttribute("tripMap", toMap(allTrips, TripDto::getId));
		model.addAttribute("totalRevenue", revenue);

		// Counts for tabs
		model.addAttribute("customerCount", allCustomers.size());
		model.addAttribute("vehicleCount", allVehicles.size());
		model.addAttribute("driverCount", allDrivers.size());
		model.addAttribute("bookingCount", allBookings.size());
		model.addAttribute("paymentCount", allPayments.size());
		model.addAttribute("tripCount", allTrips.size());
		model.addAttribute("feedbackCount", allFeedbacks.size());

		// Filtered lists for table display
		List<CustomerDto> customers = (!qLower.isEmpty() && "customers".equals(tab))
				? allCustomers.stream().filter(c -> contains(c.getName(), qLower) || contains(c.getEmail(), qLower) || String.valueOf(c.getMobile()).contains(qLower)).toList()
				: allCustomers;
		List<VehicleDto> vehicles = (!qLower.isEmpty() && "vehicles".equals(tab))
				? allVehicles.stream().filter(v -> contains(v.getVehiclename(), qLower) || contains(v.getModel(), qLower) || contains(v.getType(), qLower)).toList()
				: allVehicles;
		List<DriverDto> drivers = (!qLower.isEmpty() && "drivers".equals(tab))
				? allDrivers.stream().filter(d -> contains(d.getName(), qLower) || contains(d.getEmail(), qLower) || contains(d.getSpecialization(), qLower)).toList()
				: allDrivers;
		List<BookingDto> bookings = (!qLower.isEmpty() && "bookings".equals(tab))
				? allBookings.stream().filter(b -> contains(b.getStatus(), qLower) || String.valueOf(b.getId()).contains(qLower)).toList()
				: allBookings;
		List<PaymentDto> payments = (!qLower.isEmpty() && "payments".equals(tab))
				? allPayments.stream().filter(p -> contains(p.getStatus(), qLower) || String.valueOf(p.getId()).contains(qLower)).toList()
				: allPayments;
		List<TripDto> trips = (!qLower.isEmpty() && "trips".equals(tab))
				? allTrips.stream().filter(t -> contains(t.getTitle(), qLower) || contains(t.getRouteDetails(), qLower)).toList()
				: allTrips;
		List<FeedBackDto> feedbacks = (!qLower.isEmpty() && "feedbacks".equals(tab))
				? allFeedbacks.stream().filter(f -> contains(f.getComments(), qLower)).toList()
				: allFeedbacks;

		// Full dropdown lists for forms
		model.addAttribute("allCustomers", allCustomers);
		model.addAttribute("allVehicles", allVehicles);
		model.addAttribute("allDrivers", allDrivers);
		model.addAttribute("allBookings", allBookings);
		model.addAttribute("allTrips", allTrips);

		model.addAttribute("customers", customers);
		model.addAttribute("vehicles", vehicles);
		model.addAttribute("drivers", drivers);
		model.addAttribute("bookings", bookings);
		model.addAttribute("payments", payments);
		model.addAttribute("trips", trips);
		model.addAttribute("feedbacks", feedbacks);

		CustomerDto customerForm = new CustomerDto();
		VehicleDto vehicleForm = new VehicleDto();
		DriverDto driverForm = new DriverDto();
		BookingDto bookingForm = new BookingDto();
		bookingForm.setBookingDate(LocalDate.now());
		bookingForm.setStatus("CONFIRMED");
		PaymentDto paymentForm = new PaymentDto();
		paymentForm.setPaymentDate(LocalDate.now());
		paymentForm.setStatus("PAID");
		TripDto tripForm = new TripDto();
		tripForm.setDueDate(LocalDate.now());
		FeedBackDto feedbackForm = new FeedBackDto();
		feedbackForm.setFeedbackDate(LocalDate.now());
		feedbackForm.setRatingScores(5);

		if (editId != null) {
			try {
				switch (tab) {
					case "customers" -> customerForm = customerClient.getById(editId);
					case "vehicles" -> vehicleForm = vehicleClient.getById(editId);
					case "drivers" -> driverForm = driverClient.getById(editId);
					case "bookings" -> bookingForm = bookingClient.getById(editId);
					case "payments" -> paymentForm = paymentClient.getById(editId);
					case "trips" -> tripForm = tripClient.getById(editId);
					case "feedbacks" -> feedbackForm = feedBackClient.getById(editId);
					default -> {}
				}
			} catch (Exception e) {
				model.addAttribute("error", "Could not load record " + editId + ".");
			}
		}

		model.addAttribute("customerForm", customerForm);
		model.addAttribute("vehicleForm", vehicleForm);
		model.addAttribute("driverForm", driverForm);
		model.addAttribute("bookingForm", bookingForm);
		model.addAttribute("paymentForm", paymentForm);
		model.addAttribute("tripForm", tripForm);
		model.addAttribute("feedbackForm", feedbackForm);
		model.addAttribute("editMode", editId != null);
		return "admin";
	}

	// Admin CRUD handlers
	@PostMapping("/admin/customers/save")
	public String adminSaveCustomer(@ModelAttribute CustomerDto c, RedirectAttributes ra) {
		try {
			if (c.getId() > 0) {
				customerClient.update(c.getId(), c);
				ra.addFlashAttribute("success", "Customer " + c.getId() + " updated.");
			} else {
				CustomerDto s = customerClient.create(c);
				ra.addFlashAttribute("success", "Customer '" + s.getName() + "' added.");
			}
		} catch (Exception e) {
			ra.addFlashAttribute("error", "Could not save customer. Please check your details.");
		}
		return "redirect:/admin?tab=customers";
	}

	@PostMapping("/admin/customers/delete/{id}")
	public String adminDeleteCustomer(@PathVariable("id") int id, RedirectAttributes ra) {
		try { customerClient.delete(id); ra.addFlashAttribute("success", "Customer " + id + " deleted."); }
		catch (Exception e) { ra.addFlashAttribute("error", "Could not delete customer."); }
		return "redirect:/admin?tab=customers";
	}

	@PostMapping("/admin/vehicles/save")
	public String adminSaveVehicle(@ModelAttribute VehicleDto v, RedirectAttributes ra) {
		try {
			if (v.getId() > 0) {
				vehicleClient.update(v.getId(), v);
				ra.addFlashAttribute("success", "Vehicle " + v.getId() + " updated.");
			} else {
				VehicleDto s = vehicleClient.create(v);
				ra.addFlashAttribute("success", "Vehicle '" + s.getVehiclename() + "' added.");
			}
		} catch (Exception e) {
			ra.addFlashAttribute("error", "Could not save vehicle.");
		}
		return "redirect:/admin?tab=vehicles";
	}

	@PostMapping("/admin/vehicles/delete/{id}")
	public String adminDeleteVehicle(@PathVariable("id") int id, RedirectAttributes ra) {
		try { vehicleClient.delete(id); ra.addFlashAttribute("success", "Vehicle " + id + " deleted."); }
		catch (Exception e) { ra.addFlashAttribute("error", "Could not delete vehicle."); }
		return "redirect:/admin?tab=vehicles";
	}

	@PostMapping("/admin/drivers/save")
	public String adminSaveDriver(@ModelAttribute DriverDto d, RedirectAttributes ra) {
		try {
			if (d.getId() > 0) {
				driverClient.update(d.getId(), d);
				ra.addFlashAttribute("success", "Driver " + d.getId() + " updated.");
			} else {
				DriverDto s = driverClient.create(d);
				ra.addFlashAttribute("success", "Driver '" + s.getName() + "' registered.");
			}
		} catch (Exception e) {
			ra.addFlashAttribute("error", "Could not save driver.");
		}
		return "redirect:/admin?tab=drivers";
	}

	@PostMapping("/admin/drivers/delete/{id}")
	public String adminDeleteDriver(@PathVariable("id") int id, RedirectAttributes ra) {
		try { driverClient.delete(id); ra.addFlashAttribute("success", "Driver " + id + " deleted."); }
		catch (Exception e) { ra.addFlashAttribute("error", "Could not delete driver."); }
		return "redirect:/admin?tab=drivers";
	}

	@PostMapping("/admin/bookings/save")
	public String adminSaveBooking(@RequestParam(value = "id", defaultValue = "0") int id,
			@RequestParam("customerId") int customerId,
			@RequestParam("vehicleId") int vehicleId,
			@RequestParam("durationDays") String durationDays,
			@RequestParam("status") String status,
			@RequestParam(value = "bookingDate", required = false) String bookingDate,
			RedirectAttributes ra) {
		try {
			if (id > 0) {
				BookingDto b = new BookingDto();
				b.setId(id);
				b.setCustomerId(customerId);
				b.setVehicleId(vehicleId);
				b.setDurationDays(durationDays);
				b.setStatus(status);
				b.setBookingDate(bookingDate != null && !bookingDate.isBlank() ? LocalDate.parse(bookingDate) : LocalDate.now());
				bookingClient.update(id, b);
				ra.addFlashAttribute("success", "Booking " + id + " updated.");
			} else {
				BookingDto b = new BookingDto();
				b.setCustomerId(customerId);
				b.setVehicleId(vehicleId);
				b.setDurationDays(durationDays);
				b.setStatus(status);
				BookingDto s = bookingClient.create(b);
				ra.addFlashAttribute("success", "Booking " + s.getId() + " created.");
			}
		} catch (Exception e) {
			ra.addFlashAttribute("error", "Could not save booking. Check selected customer and vehicle.");
		}
		return "redirect:/admin?tab=bookings";
	}

	@PostMapping("/admin/bookings/delete/{id}")
	public String adminDeleteBooking(@PathVariable("id") int id, RedirectAttributes ra) {
		try { bookingClient.delete(id); ra.addFlashAttribute("success", "Booking " + id + " deleted."); }
		catch (Exception e) { ra.addFlashAttribute("error", "Could not delete booking."); }
		return "redirect:/admin?tab=bookings";
	}

	@PostMapping("/admin/payments/save")
	public String adminSavePayment(@RequestParam(value = "id", defaultValue = "0") int id,
			@RequestParam("bookingId") int bookingId,
			@RequestParam("customerId") int customerId,
			@RequestParam("amount") int amount,
			@RequestParam("status") String status,
			@RequestParam(value = "paymentDate", required = false) String paymentDate,
			RedirectAttributes ra) {
		try {
			if (id > 0) {
				PaymentDto p = new PaymentDto();
				p.setId(id);
				p.setBookingId(bookingId);
				p.setCustomerId(customerId);
				p.setAmount(amount);
				p.setStatus(status);
				p.setPaymentDate(paymentDate != null && !paymentDate.isBlank() ? LocalDate.parse(paymentDate) : LocalDate.now());
				paymentClient.update(id, p);
				ra.addFlashAttribute("success", "Payment " + id + " updated.");
			} else {
				PaymentDto req = new PaymentDto();
			req.setCustomerId(customerId);
			req.setBookingId(bookingId);
			req.setStatus(status);
			req.setAmount(amount);
			paymentClient.create(req);
				ra.addFlashAttribute("success", "Payment recorded successfully.");
			}
		} catch (Exception e) {
			ra.addFlashAttribute("error", "Could not save payment. Check selected booking and customer.");
		}
		return "redirect:/admin?tab=payments";
	}

	@PostMapping("/admin/payments/{id}/status")
	public String adminUpdatePaymentStatus(@PathVariable("id") int id,
			@RequestParam("status") String status, RedirectAttributes ra) {
		try {
			PaymentDto existing = paymentClient.getById(id);
			existing.setStatus(status);
			paymentClient.update(id, existing);
			ra.addFlashAttribute("success", "Payment " + id + " updated to " + status + ".");
		} catch (Exception e) {
			ra.addFlashAttribute("error", "Could not update payment status.");
		}
		return "redirect:/admin?tab=payments";
	}

	@PostMapping("/admin/payments/delete/{id}")
	public String adminDeletePayment(@PathVariable("id") int id, RedirectAttributes ra) {
		try { paymentClient.delete(id); ra.addFlashAttribute("success", "Payment " + id + " deleted."); }
		catch (Exception e) { ra.addFlashAttribute("error", "Could not delete payment."); }
		return "redirect:/admin?tab=payments";
	}

	@PostMapping("/admin/trips/save")
	public String adminSaveTrip(@RequestParam(value = "id", defaultValue = "0") int id,
			@RequestParam("title") String title,
			@RequestParam("routeDetails") String routeDetails,
			@RequestParam("vehicleId") int vehicleId,
			@RequestParam("driverId") int driverId,
			@RequestParam(value = "dueDate", required = false) String dueDate,
			RedirectAttributes ra) {
		try {
			if (id > 0) {
				TripDto t = new TripDto();
				t.setId(id);
				t.setTitle(title);
				t.setRouteDetails(routeDetails);
				t.setVehicleId(vehicleId);
				t.setDriverId(driverId);
				t.setDueDate(dueDate != null && !dueDate.isBlank() ? LocalDate.parse(dueDate) : LocalDate.now());
				tripClient.update(id, t);
				ra.addFlashAttribute("success", "Trip " + id + " updated.");
			} else {
				TripDto t = new TripDto();
				t.setTitle(title);
				t.setRouteDetails(routeDetails);
				t.setVehicleId(vehicleId);
				t.setDriverId(driverId);
				tripClient.create(t);
				ra.addFlashAttribute("success", "Trip '" + title + "' scheduled.");
			}
		} catch (Exception e) {
			ra.addFlashAttribute("error", "Could not save trip. Check selected vehicle and driver.");
		}
		return "redirect:/admin?tab=trips";
	}

	@PostMapping("/admin/trips/delete/{id}")
	public String adminDeleteTrip(@PathVariable("id") int id, RedirectAttributes ra) {
		try { tripClient.delete(id); ra.addFlashAttribute("success", "Trip " + id + " deleted."); }
		catch (Exception e) { ra.addFlashAttribute("error", "Could not delete trip."); }
		return "redirect:/admin?tab=trips";
	}

	@PostMapping("/admin/feedbacks/save")
	public String adminSaveFeedback(@RequestParam(value = "id", defaultValue = "0") int id,
			@RequestParam("bookingId") int bookingId,
			@RequestParam("customerId") int customerId,
			@RequestParam("tripId") int tripId,
			@RequestParam("ratingScores") int ratingScores,
			@RequestParam("comments") String comments,
			RedirectAttributes ra) {
		try {
			if (id > 0) {
				FeedBackDto f = new FeedBackDto();
				f.setId(id);
				f.setBookingId(bookingId);
				f.setCustomerId(customerId);
				f.setTripId(tripId);
				f.setRatingScores(ratingScores);
				f.setComments(comments);
				f.setFeedbackDate(LocalDate.now());
				feedBackClient.update(id, f);
				ra.addFlashAttribute("success", "Feedback " + id + " updated.");
			} else {
				FeedBackDto req = new FeedBackDto();
			req.setCustomerId(customerId);
			req.setBookingId(bookingId);
			req.setTripId(tripId);
			req.setComments(comments);
			req.setRatingScores(ratingScores);
			feedBackClient.create(req);
				ra.addFlashAttribute("success", "Feedback added.");
			}
		} catch (Exception e) {
			ra.addFlashAttribute("error", "Could not save feedback.");
		}
		return "redirect:/admin?tab=feedbacks";
	}

	@PostMapping("/admin/feedbacks/delete/{id}")
	public String adminDeleteFeedback(@PathVariable("id") int id, RedirectAttributes ra) {
		try { feedBackClient.delete(id); ra.addFlashAttribute("success", "Feedback " + id + " deleted."); }
		catch (Exception e) { ra.addFlashAttribute("error", "Could not delete feedback."); }
		return "redirect:/admin?tab=feedbacks";
	}

	// Clean shortcut routes
	@GetMapping("/customers") public String rCustomers() { return "redirect:/admin?tab=customers"; }
	@GetMapping("/vehicles") public String rVehicles() { return "redirect:/fleet"; }
	@GetMapping("/drivers") public String rDrivers() { return "redirect:/admin?tab=drivers"; }
	@GetMapping("/bookings") public String rBookings() { return "redirect:/admin?tab=bookings"; }
	@GetMapping("/payments") public String rPayments() { return "redirect:/checkout"; }
	@GetMapping("/trips") public String rTrips() { return "redirect:/admin?tab=trips"; }
	@GetMapping("/feedbacks") public String rFeedbacks() { return "redirect:/reviews"; }

	// ===================== HELPERS =====================
	@FunctionalInterface
	private interface SupplierWithException<T> { T get() throws Exception; }

	private <T> List<T> safeList(SupplierWithException<List<T>> supplier) {
		try {
			List<T> r = supplier.get();
			return r != null ? r : List.of();
		} catch (Exception e) {
			return List.of();
		}
	}

	private <T> Map<Integer, T> toMap(List<T> list, Function<T, Integer> keyFn) {
		return list.stream().collect(Collectors.toMap(keyFn, Function.identity(), (a, b) -> a));
	}

	private boolean contains(String text, String qLower) {
		return text != null && text.toLowerCase().contains(qLower);
	}

	private int parseDays(String raw) {
		if (raw == null) return 1;
		String digits = raw.replaceAll("[^0-9]", "");
		if (digits.isEmpty()) return 1;
		try { return Math.max(1, Integer.parseInt(digits)); } catch (Exception e) { return 1; }
	}
}
