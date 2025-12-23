package mk.ukim.finki.wp.lab.web.controller;

import mk.ukim.finki.wp.lab.model.Chef;
import mk.ukim.finki.wp.lab.model.Dish;
import mk.ukim.finki.wp.lab.service.ChefService;
import mk.ukim.finki.wp.lab.service.DishService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
public class DishController {

    private final DishService dishService;
    private final ChefService chefService;

    public DishController(DishService dishService, ChefService chefService) {
        this.dishService = dishService;
        this.chefService = chefService;
    }

    @PostMapping("/dish")
    public String listDishesAfterChefSelection(@RequestParam Long chefId, Model model) {
        Chef chef = this.chefService.findById(chefId);
        model.addAttribute("chefId", chefId);
        if (chef != null) {
            model.addAttribute("chefName", chef.getFirstName() + " " + chef.getLastName());
        }
        model.addAttribute("dishes", dishService.listDishes());
        return "dishesList";
    }

    @PostMapping("/chefDetails")
    public String showChefDetails(@RequestParam Long chefId, @RequestParam Long dishId, Model model) {
        Dish dish = this.dishService.findById(dishId);
        Chef chef = null;
        if (dish != null) {
            chef = this.chefService.addDishToChef(chefId, dish.getDishId());
        }
        if (chef == null) {
            return "redirect:/listChefs?error=ChefOrDishNotFound";
        }
        model.addAttribute("chef", chef);
        return "chefDetails";
    }


    @GetMapping("/dishes")
    public String getDishesPage(@RequestParam(required = false) String error, Model model) {
        if (error != null && !error.isEmpty()) {
            model.addAttribute("hasError", true);
            model.addAttribute("error", error);
        }
        List<Dish> dishes = this.dishService.listDishes();
        model.addAttribute("dishes", dishes);
        return "listDishes";
    }

    @PostMapping("/dishes/add")
    public String saveDish(@RequestParam String dishId,
                           @RequestParam String name,
                           @RequestParam String cuisine,
                           @RequestParam int preparationTime,
                           @RequestParam Long chefId) {
        this.dishService.create(dishId, name, cuisine, preparationTime, chefId);
        return "redirect:/dishes";
    }

    @PostMapping("/dishes/edit/{id}")
    public String editDish(@PathVariable Long id,
                           @RequestParam String dishId,
                           @RequestParam String name,
                           @RequestParam String cuisine,
                           @RequestParam int preparationTime,
                           @RequestParam Long chefId) {
        this.dishService.update(id, dishId, name, cuisine, preparationTime, chefId);
        return "redirect:/dishes";
    }

    @PostMapping("/dishes/delete/{id}")
    public String deleteDish(@PathVariable Long id) {
        this.dishService.delete(id);
        return "redirect:/dishes";
    }

    @GetMapping("/dishes/dish-form")
    public String getAddDishPage(Model model) {
        List<Chef> chefs = this.chefService.listChefs();
        model.addAttribute("chefs", chefs);
        model.addAttribute("dish", new Dish());
        return "dish-form";
    }

    @GetMapping("/dishes/dish-form/{id}")
    public String getEditDishForm(@PathVariable Long id, Model model) {
        Dish dish = this.dishService.findById(id);
        List<Chef> chefs = this.chefService.listChefs();
        model.addAttribute("chefs", chefs);
        model.addAttribute("dish", dish);
        return "dish-form";
    }
}
