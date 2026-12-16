package com.helpdesk.controller;

import com.helpdesk.entity.Ticket;
import com.helpdesk.service.TicketService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/tickets")
    public String listTickets(@RequestParam(required = false) String status,
                              @RequestParam(required = false) String keyword,
                              Model model) {
        model.addAttribute("tickets", ticketService.getTickets(status, keyword));
        model.addAttribute("openCount", ticketService.getOpenCount());
        model.addAttribute("inProgressCount", ticketService.getInProgressCount());
        model.addAttribute("resolvedCount", ticketService.getResolvedCount());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("keyword", keyword);
        return "ticketList";
    }

    @GetMapping("/tickets/new")
    public String newTicket(Model model) {
        model.addAttribute("ticket", new Ticket());
        return "ticketForm";
    }

    @PostMapping("/tickets/save")
    public String saveTicket(@ModelAttribute Ticket ticket) {
        ticketService.saveTicket(ticket);
        return "redirect:/tickets";
    }

    @GetMapping("/tickets/edit/{id}")
    public String editTicket(@PathVariable Long id, Model model) {
        model.addAttribute("ticket", ticketService.getTicketById(id));
        return "ticketEdit";
    }

    @GetMapping("/tickets/delete/{id}")
    public String deleteTicket(@PathVariable Long id) {
        ticketService.deleteTicket(id);
        return "redirect:/tickets";
    }

    @PostMapping("/tickets/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam String status) {
        ticketService.updateTicketStatus(id, status);
        return "redirect:/tickets";
    }
}
