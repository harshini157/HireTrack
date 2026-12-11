
package com.hiretrack.controller;
import org.springframework.security.access.prepost.PreAuthorize;
import com.hiretrack.model.*;
import com.hiretrack.repository.*;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final CandidateRepository candidates;
    private final InterviewerRepository interviewers;
    private final InterviewRepository interviews;
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public ApiController(
            CandidateRepository c,
            InterviewerRepository r,
            InterviewRepository i,
            UserRepository users,
            PasswordEncoder passwordEncoder) {

        candidates = c;
        interviewers = r;
        interviews = i;
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    // ================= CANDIDATES =================

   
    // ================= CANDIDATES =================

    @PreAuthorize("hasRole('HR')")
    @GetMapping("/candidates")
    public List<Candidate> candidates() {
        return candidates.findAll();
    }

    @PreAuthorize("hasRole('HR')")
    @PostMapping("/candidates")
    @ResponseStatus(HttpStatus.CREATED)
    public Candidate addCandidate(@RequestBody Candidate c) {
        c.setId(null);

        if (c.getStatus() == null) {
            c.setStatus("Pending");
        }

        return candidates.save(c);
    }

    @PreAuthorize("hasRole('HR')")
    @PutMapping("/candidates/{id}")
    public Candidate editCandidate(
            @PathVariable Long id,
            @RequestBody Candidate c) {

        Candidate old = candidates.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND));

        old.setFullName(c.getFullName());
        old.setEmail(c.getEmail());
        old.setPhone(c.getPhone());
        old.setJobRole(c.getJobRole());
        old.setStatus(c.getStatus());

        return candidates.save(old);
    }

    @PreAuthorize("hasRole('HR')")
    @DeleteMapping("/candidates/{id}")
    public void deleteCandidate(@PathVariable Long id) {
        try {
            candidates.deleteById(id);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Candidate may have scheduled interviews.");
        }
    }

    // ================= INTERVIEWERS =================

    // ================= INTERVIEWERS =================

    @PreAuthorize("hasRole('HR')")
    @GetMapping("/interviewers")
    public List<Interviewer> interviewers() {
        return interviewers.findAll();
    }

    // Add interviewer and automatically create login account
    @PreAuthorize("hasRole('HR')")
    @PostMapping("/interviewers")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Interviewer addInterviewer(@RequestBody Interviewer i) {

        i.setId(null);

        if (i.getFullName() == null || i.getFullName().isBlank()
                || i.getEmail() == null || i.getEmail().isBlank()
                || i.getSpecialization() == null
                || i.getSpecialization().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Name, email and specialization are required.");
        }

        String email = i.getEmail().trim();

if (users.existsByEmail(email)
        || interviewers.existsByEmail(email)) {

    throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "An interviewer or account already exists with this email.");
}

i.setEmail(email);

        i.setEmail(i.getEmail().trim());

        Interviewer saved = interviewers.save(i);

        AppUser user = new AppUser();

        user.setFullName(saved.getFullName());
        user.setEmail(saved.getEmail());
        user.setPassword(
                passwordEncoder.encode("Welcome@123"));
        user.setRole("INTERVIEWER");
        user.setInterviewer(saved);

        users.save(user);

        return saved;
    }

@PreAuthorize("hasRole('HR')")
@PutMapping("/interviewers/{id}")
@Transactional
public Interviewer editInterviewer(
        @PathVariable Long id,
        @RequestBody Interviewer i) {

    Interviewer old = interviewers.findById(id)
            .orElseThrow(() ->
                    new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Interviewer not found."));

    if (i.getFullName() == null || i.getFullName().isBlank()
            || i.getEmail() == null || i.getEmail().isBlank()
            || i.getSpecialization() == null
            || i.getSpecialization().isBlank()) {

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Name, email and specialization are required.");
    }

    String fullName = i.getFullName().trim();
    String email = i.getEmail().trim();
    String specialization = i.getSpecialization().trim();

    AppUser linkedUser = users.findByInterviewerId(id)
            .orElseThrow(() ->
                    new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "No login account is linked to this interviewer."));

    boolean emailChanged = !email.equalsIgnoreCase(
            old.getEmail().trim());

    if (emailChanged) {

        if (interviewers.existsByEmail(email)
                || users.findByEmail(email)
                        .filter(existing ->
                                !existing.getId().equals(linkedUser.getId()))
                        .isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This email is already registered.");
        }
    }

    // Update interviewer table
    old.setFullName(fullName);
    old.setEmail(email);
    old.setSpecialization(specialization);

    // Update login account table
    linkedUser.setFullName(fullName);
    linkedUser.setEmail(email);

    users.save(linkedUser);
    return interviewers.save(old);
}
    @PreAuthorize("hasRole('HR')")
    @DeleteMapping("/interviewers/{id}")
    public void deleteInterviewer(@PathVariable Long id) {
        try {
            interviewers.deleteById(id);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Interviewer may have scheduled interviews.");
        }
    }


    // ================= INTERVIEWS =================

    
    // ================= INTERVIEWS =================

    @PreAuthorize("hasRole('HR')")
    @GetMapping("/interviews")
    public List<Interview> allInterviews() {

        return interviews.findAll()
                .stream()
                .sorted(Comparator.comparing(
                        Interview::getStartTime,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @PreAuthorize("hasRole('HR')")
    @PostMapping("/interviews")
    @ResponseStatus(HttpStatus.CREATED)
    public Interview schedule(@RequestBody Interview in) {

        Candidate c = candidates.findById(
                in.getCandidate() == null
                        ? -1
                        : in.getCandidate().getId()
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Choose a valid candidate"));

        Interviewer r = interviewers.findById(
                in.getInterviewer() == null
                        ? -1
                        : in.getInterviewer().getId()
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Choose a valid interviewer"));

        if (in.getStartTime() == null
                || in.getEndTime() == null
                || !in.getEndTime().isAfter(in.getStartTime())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End time must be after start time.");
        }

        var busy = interviews
                .findByInterviewerIdAndStatusNotAndStartTimeLessThanAndEndTimeGreaterThan(
                        r.getId(),
                        "Cancelled",
                        in.getEndTime(),
                        in.getStartTime());

        if (!busy.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Interviewer is already booked for this time.");
        }

        var candidateBusy = interviews
                .findByCandidateIdAndStatusNotAndStartTimeLessThanAndEndTimeGreaterThan(
                        c.getId(),
                        "Cancelled",
                        in.getEndTime(),
                        in.getStartTime());

        if (!candidateBusy.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Candidate already has an interview at this time.");
        }

        in.setCandidate(c);
        in.setInterviewer(r);

        if (in.getStatus() == null) {
            in.setStatus("Scheduled");
        }

        return interviews.save(in);
    }

    @PreAuthorize("hasRole('HR')")
    @PatchMapping("/interviews/{id}/status")
    public Interview status(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        Interview i = interviews.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND));

        String s = body.get("status");

        if (!List.of("Scheduled", "Completed", "Cancelled").contains(s)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid status");
        }

        i.setStatus(s);

        return interviews.save(i);
    }

    // ================= DASHBOARD =================

    
    // ================= DASHBOARD =================

    @PreAuthorize("hasRole('HR')")
    @GetMapping("/dashboard")
    public Map<String, Long> dashboard() {

        return Map.of(
                "totalCandidates", candidates.count(),
                "totalInterviewers", interviewers.count(),
                "totalInterviews", interviews.count(),

                "upcomingInterviews",
                interviews.findAll().stream()
                        .filter(i ->
                                "Scheduled".equals(i.getStatus())
                                && i.getStartTime() != null
                                && i.getStartTime().toLocalDate()
                                        .isAfter(LocalDate.now().minusDays(1)))
                        .count(),

                "completedInterviews",
                interviews.countByStatus("Completed")
        );
    }

}
