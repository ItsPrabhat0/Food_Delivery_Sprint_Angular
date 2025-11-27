package com.example.demo;

import com.example.demo.entity.MenuItem;
import com.example.demo.entity.Restaurant;
import com.example.demo.repository.MenuItemRepository;
import com.example.demo.repository.RestaurantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataSeeder implements CommandLineRunner {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    public DataSeeder(RestaurantRepository restaurantRepository, MenuItemRepository menuItemRepository) {
        this.restaurantRepository = restaurantRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        seedRestaurantsAndMenuItems();
        openAllRestaurants();
    }

    private void openAllRestaurants() {
        java.util.List<Restaurant> restaurants = restaurantRepository.findAll();
        for (Restaurant restaurant : restaurants) {
            if (!restaurant.isOpen()) {
                restaurant.setOpen(true);
                restaurantRepository.save(restaurant);
            }
        }
    }

   private void seedRestaurantsAndMenuItems() {
    // 1. The Green Bowl
    createRestaurant("The Green Bowl", "Healthy Vegetarian", "101 Garden St", "555-0201", "08:00 AM - 08:00 PM", "Main Course",
            new String[]{"Quinoa Salad", "12", "Veggie Wrap", "10", "Lentil Soup", "6", "Avocado Toast", "8"});

    // 2. Fiesta Tacos
    createRestaurant("Fiesta Tacos", "Authentic Mexican Tacos", "202 Fiesta Rd", "555-0202", "10:00 AM - 10:00 PM", "Main Course",
            new String[]{"Carnitas Taco", "5", "Chicken Tinga Taco", "6", "Nachos Supreme", "9", "Churros", "4"});

    // 3. Noodle Nirvana
    createRestaurant("Noodle Nirvana", "Asian Noodles & More", "303 Noodle Ave", "555-0203", "11:00 AM - 09:00 PM", "Main Course",
            new String[]{"Beef Ramen", "14", "Veg Pad Thai", "12", "Dumplings", "7", "Miso Soup", "4"});

    // 4. Grill House
    createRestaurant("Grill House", "Steaks & BBQ", "404 Steak St", "555-0204", "12:00 PM - 11:00 PM", "Main Course",
            new String[]{"Grilled Ribeye", "22", "BBQ Chicken", "16", "Mac & Cheese", "8", "Corn on the Cob", "5"});

    // 5. Pizza Corner
    createRestaurant("Pizza Corner", "Handmade Pizzas", "505 Pizza Ln", "555-0205", "11:00 AM - 11:00 PM", "Main Course",
            new String[]{"Four Cheese Pizza", "13", "BBQ Chicken Pizza", "14", "Garlic Breadsticks", "7", "Caprese Salad", "8"});

    // 6. Sweet Harmony
    createRestaurant("Sweet Harmony", "Desserts & Pastries", "606 Sugar Rd", "555-0206", "09:00 AM - 08:00 PM", "Dessert",
            new String[]{"Chocolate Mousse", "7", "Lemon Tart", "6", "Cupcake", "5", "Ice Cream Sundae", "5"});

    // 7. Curry Junction
    createRestaurant("Curry Junction", "Indian Street Food", "707 Spice St", "555-0207", "10:00 AM - 10:00 PM", "Main Course",
            new String[]{"Chicken Tikka Masala", "14", "Aloo Gobi", "10", "Naan", "3", "Biryani", "12"});

    // 8. Vegan Delight
    createRestaurant("Vegan Delight", "Plant-Based Specialties", "808 Vegan Blvd", "555-0208", "09:00 AM - 09:00 PM", "Main Course",
            new String[]{"Tofu Stir Fry", "12", "Chickpea Salad", "11", "Vegan Burger", "14", "Smoothie Bowl", "7"});

    // 9. Ocean's Catch
    createRestaurant("Ocean's Catch", "Seafood Specials", "909 Ocean Ave", "555-0209", "11:00 AM - 10:00 PM", "Main Course",
            new String[]{"Grilled Salmon", "16", "Fish Tacos", "14", "Clam Chowder", "8", "Shrimp Skewers", "16"});

    // 10. Morning Glory
    createRestaurant("Morning Glory", "Breakfast & Brunch", "1010 Sunrise St", "555-0210", "06:00 AM - 02:00 PM", "Breakfast",
            new String[]{"Avocado Bagel", "7", "Pancakes", "9", "Scrambled Eggs", "6", "Smoothie", "5"});

    // 11. Kebab House
    createRestaurant("Kebab House", "Middle Eastern Delights", "1111 Grill Blvd", "555-0211", "11:00 AM - 11:00 PM", "Main Course",
            new String[]{"Lamb Kebab", "14", "Falafel Plate", "11", "Hummus & Pita", "7", "Baklava", "5"});

    // 12. Bistro Italiano
    createRestaurant("Bistro Italiano", "Italian Cuisine", "1212 Pasta Rd", "555-0212", "11:00 AM - 10:00 PM", "Main Course",
            new String[]{"Lasagna", "15", "Spaghetti Bolognese", "14", "Bruschetta", "7", "Tiramisu", "7"});

    // 13. Burger Bistro
    createRestaurant("Burger Bistro", "Gourmet Burgers", "1313 Burger Way", "555-0213", "10:00 AM - 11:00 PM", "Main Course",
            new String[]{"Cheese Burger", "10", "Veggie Burger", "9", "Fries", "4", "Milkshake", "5"});

    // 14. Thai Spice
    createRestaurant("Thai Spice", "Thai Cuisine", "1414 Spice St", "555-0214", "11:00 AM - 10:00 PM", "Main Course",
            new String[]{"Green Curry", "14", "Pad See Ew", "12", "Tom Yum Soup", "7", "Spring Rolls", "5"});

    // 15. Dessert Haven
    createRestaurant("Dessert Haven", "Sweet Treats & Cakes", "1515 Sugar Ln", "555-0215", "09:00 AM - 09:00 PM", "Dessert",
            new String[]{"Cheesecake", "7", "Brownie", "4", "Fruit Tart", "6", "Ice Cream", "5"});
}

    private void createRestaurant(String name, String description, String address, String contact, String hours, String defaultCategory, String[] items) {
        Restaurant restaurant = restaurantRepository.findByName(name).orElse(null);

        if (restaurant == null) {
            restaurant = new Restaurant();
            restaurant.setName(name);
            restaurant.setDescription(description);
            restaurant.setAddress(address);
            restaurant.setContactInfo(contact);
            restaurant.setOwnerId(1L); // Default owner
            restaurant.setOpeningHours(hours);
            restaurant.setOpen(true);
            restaurant = restaurantRepository.save(restaurant);
        }

        // Check if menu items exist, if not add them
        if (menuItemRepository.findByRestaurantId(restaurant.getId()).isEmpty()) {
            for (int i = 0; i < items.length; i += 2) {
                String itemName = items[i];
                BigDecimal price = new BigDecimal(items[i + 1]);

                MenuItem menuItem = new MenuItem();
                menuItem.setName(itemName);
                menuItem.setDescription("Delicious " + itemName + " prepared fresh.");
                menuItem.setPrice(price);
                menuItem.setAvailable(true);
                menuItem.setCategory(defaultCategory);
                menuItem.setRestaurant(restaurant);
                // Using a placeholder image service
                menuItem.setImageUrl("https://placehold.co/600x400?text=" + itemName.replace(" ", "+"));

                menuItemRepository.save(menuItem);
            }
        }
    }
}
