package com.example.data

import com.example.model.CategoryId
import com.example.model.WordCategory

object WordDecks {
    val categories: List<WordCategory> = listOf(
        WordCategory(
            id = CategoryId.ANIME,
            title = "Anime",
            displayedWordCount = 120,
            words = listOf(
                "Attack on Titan", "Naruto", "One Piece", "Death Note", "Demon Slayer",
                "Jujutsu Kaisen", "Dragon Ball Z", "Fullmetal Alchemist", "Hunter x Hunter",
                "My Hero Academia", "Chainsaw Man", "Spy x Family", "Bleach", "Tokyo Ghoul",
                "Cowboy Bebop", "Neon Genesis Evangelion", "One Punch Man", "Mob Psycho 100",
                "Steins;Gate", "Code Geass", "Haikyuu!!", "Vinland Saga", "Solo Leveling",
                "Spirited Away", "Your Name", "Akira", "Princess Mononoke", "Howl's Moving Castle",
                "Goku", "Levi Ackerman", "Gojo Satoru", "Luffy", "Light Yagami", "Tanjiro",
                "Killua", "Pikachu", "Sailor Moon", "Sharingan", "Kamehameha", "Titan"
            )
        ),
        WordCategory(
            id = CategoryId.TV_MOVIES,
            title = "TV Shows & Movies",
            displayedWordCount = 150,
            words = listOf(
                "Breaking Bad", "Stranger Things", "The Office", "Game of Thrones", "Succession",
                "Squid Game", "Friends", "The Sopranos", "The Bear", "Severance",
                "Inception", "Interstellar", "The Dark Knight", "Parasite", "Dune",
                "Pulp Fiction", "The Godfather", "Jurassic Park", "Titanic", "The Matrix",
                "Spider-Man", "Avengers: Endgame", "Oppenheimer", "Barbie", "Everything Everywhere",
                "Shrek", "Toy Story", "Finding Nemo", "The Lion King", "Harry Potter",
                "Star Wars", "Lord of the Rings", "Ted Lasso", "Sherlock", "Wednesday",
                "Black Mirror", "The Mandalorian", "Top Gun", "Avatar", "Gladiator"
            )
        ),
        WordCategory(
            id = CategoryId.FOOTBALL,
            title = "Football",
            displayedWordCount = 110,
            words = listOf(
                "Lionel Messi", "Cristiano Ronaldo", "Kylian Mbappé", "Erling Haaland", "Jude Bellingham",
                "Mohamed Salah", "Vinícius Júnior", "Neymar Jr", "Kevin De Bruyne", "Luka Modrić",
                "Real Madrid", "FC Barcelona", "Manchester City", "Liverpool", "Arsenal",
                "Bayern Munich", "Paris Saint-Germain", "AC Milan", "Inter Milan", "Chelsea",
                "Champions League", "World Cup", "Premier League", "La Liga", "Penalty Kick",
                "Offside Trap", "Free Kick", "Corner Flag", "Red Card", "VAR Review",
                "Bicycle Kick", "Hat-Trick", "Golden Boot", "Ballon d'Or", "Camp Nou",
                "Wembley Stadium", "Old Trafford", "Santiago Bernabéu", "Goalkeeper", "Nutmeg"
            )
        ),
        WordCategory(
            id = CategoryId.FOOD_DRINKS,
            title = "Food & Drinks",
            displayedWordCount = 140,
            words = listOf(
                "Sushi", "Neapolitan Pizza", "Ramen", "Tacos", "Croissant",
                "Pad Thai", "Burger & Fries", "Tiramisu", "Shawarma", "Falafel",
                "Gelato", "Matcha Latte", "Espresso", "Boba Tea", "Cappuccino",
                "Paella", "Pho", "Dumplings", "Cheesecake", "Pancakes",
                "Avocado Toast", "Carbonara", "Lasagna", "Biryani", "Butter Chicken",
                "Ceviche", "Churros", "Macarons", "Guacamole", "Hummus",
                "Chocolate Fondue", "Iced Americano", "Mango Smoothie", "Lemonade", "Mojito",
                "Crème Brûlée", "Kimchi", "Bibimbap", "Waffles", "Baklava"
            )
        ),
        WordCategory(
            id = CategoryId.VIDEO_GAMES,
            title = "Video Games",
            displayedWordCount = 130,
            words = listOf(
                "Minecraft", "Fortnite", "Elden Ring", "The Legend of Zelda", "Mario Kart",
                "Grand Theft Auto", "Red Dead Redemption", "Counter-Strike", "Valorant", "League of Legends",
                "Overwatch", "Apex Legends", "Rocket League", "Among Us", "Baldur's Gate 3",
                "God of War", "The Last of Us", "Cyberpunk 2077", "The Witcher 3", "Halo",
                "Pokémon", "Super Smash Bros", "Call of Duty", "FIFA / EA FC", "Genshin Impact",
                "Hollow Knight", "Hades", "Stardew Valley", "Tetris", "Pac-Man",
                "Portal", "Half-Life", "Skyrim", "Dark Souls", "Street Fighter",
                "Mortal Kombat", "Spider-Man PS5", "Animal Crossing", "Roblox", "Fall Guys"
            )
        ),
        WordCategory(
            id = CategoryId.COUNTRIES_CITIES,
            title = "Countries & Cities",
            displayedWordCount = 105,
            words = listOf(
                "Tokyo", "Paris", "New York", "London", "Dubai",
                "Cairo", "Istanbul", "Rome", "Barcelona", "Seoul",
                "Kyoto", "Rio de Janeiro", "Sydney", "Singapore", "Amsterdam",
                "Marrakech", "Reykjavik", "Santorini", "Bangkok", "Toronto",
                "Japan", "Brazil", "Italy", "Egypt", "Morocco",
                "Iceland", "Switzerland", "South Korea", "Australia", "Canada",
                "Mexico", "Greece", "Portugal", "Norway", "Thailand",
                "Argentina", "India", "Germany", "Spain", "New Zealand"
            )
        ),
        WordCategory(
            id = CategoryId.CELEBRITIES_ATHLETES,
            title = "Celebrities & Athletes",
            displayedWordCount = 115,
            words = listOf(
                "Taylor Swift", "Beyoncé", "Kendrick Lamar", "Rihanna", "Drake",
                "Billie Eilish", "The Weeknd", "Bad Bunny", "Bruno Mars", "Adele",
                "Leonardo DiCaprio", "Zendaya", "Tom Holland", "Keanu Reeves", "Margot Robbie",
                "Ryan Reynolds", "Dwayne Johnson", "Robert Downey Jr.", "Emma Stone", "Pedro Pascal",
                "LeBron James", "Stephen Curry", "Serena Williams", "Usain Bolt", "Simone Biles",
                "Lewis Hamilton", "Max Verstappen", "Novak Djokovic", "Roger Federer", "Rafael Nadal",
                "Michael Jordan", "Kobe Bryant", "Shohei Ohtani", "Tiger Woods", "Muhammad Ali",
                "Ariana Grande", "Lady Gaga", "Cillian Murphy", "Timothée Chalamet", "Shakira"
            )
        ),
        WordCategory(
            id = CategoryId.ANIMALS,
            title = "Animals",
            displayedWordCount = 95,
            words = listOf(
                "Penguin", "Octopus", "Chameleon", "Cheetah", "Red Panda",
                "Dolphin", "Snow Leopard", "Flamingo", "Platypus", "Koala",
                "Kangaroo", "Grizzly Bear", "Arctic Fox", "Bald Eagle", "Owl",
                "Elephant", "Giraffe", "Hippopotamus", "Rhinoceros", "Zebra",
                "Hedgehog", "Sloth", "Capybara", "Meerkat", "Orca",
                "Hammerhead Shark", "Sea Turtle", "Jellyfish", "Peacock", "Hummingbird",
                "Wolf", "Gorilla", "Orangutan", "Komodo Dragon", "Axolotl",
                "Narwhal", "Raccoon", "Otter", "Falcon", "Scorpion"
            )
        )
    )

    fun byId(id: CategoryId): WordCategory =
        categories.firstOrNull { it.id == id } ?: categories.first()
}
