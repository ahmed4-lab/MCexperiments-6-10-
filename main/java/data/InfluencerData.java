package com.instabusiness.app.data;

import com.instabusiness.app.R;
import com.instabusiness.app.models.Influencer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class InfluencerData {

    private static List<Influencer> cached = null;

    public static List<Influencer> getAll() {
        if (cached != null) return cached;
        cached = generate();
        return cached;
    }

    private static final String[] FIRST_NAMES = {
        "Ananya","Rohan","Priya","Karan","Shruti","Vikram","Neha","Arjun","Kavya","Sameer",
        "Divya","Aditya","Meera","Rahul","Pooja","Siddharth","Anjali","Nikhil","Ritika","Ayesha",
        "Deepak","Sneha","Varun","Ishaan","Tanya","Mohit","Simran","Rishi","Aditi","Parth",
        "Zara","Dev","Radhika","Aakash","Nidhi","Suresh","Pallavi","Kartik","Manisha","Abhishek",
        "Swati","Lokesh","Garima","Yash","Sonali","Tarun","Megha","Hardik","Ritu","Chirag",
        "Avni","Roshan","Leela","Farhan","Tanisha","Gaurav","Isha","Kunal","Nisha","Vikas",
        "Shweta","Aman","Divyanka","Kabir","Juhi","Rohit","Sakshi","Abhinav","Preeti","Sanjay",
        "Kriti","Mihir","Lavanya","Dhanush","Payal","Aryan","Komal","Vivek","Ankur","Bhavya",
        "Rajesh","Sonal","Dhruv","Falguni","Aniket","Riya","Sachin","Parul","Yuvraj","Heena",
        "Tejas","Dipali","Omkar","Vrinda","Kshitij","Nandini","Akshay","Bhumi","Chetan","Damini"
    };

    private static final String[] LAST_NAMES = {
        "Kapoor","Singh","Malhotra","Verma","Nair","Rao","Patel","Mehta","Reddy","Shah",
        "Kumar","Joshi","Sharma","Gupta","Iyer","Das","Mishra","Bajaj","Sood","Tyagi",
        "Tiwari","Jain","Nambiar","Bhatt","Suri","Kapila","Kaur","Agarwal","Bose","Vyas",
        "Khan","Pillai","Mukherjee","Khanna","Bansal","Krishnan","Hegde","Arora","Dutta","Rawat",
        "Chadha","Menon","Chawla","Patil","Sethi","Bhardwaj","Chopra","Bhat","Naik","Pandey"
    };

    private static final String[] DOMAINS = {
        "Food","Fitness","Tech","Fashion","Gaming","Travel","Beauty"
    };

    private static final String[] LOCATIONS = {
        "Bangalore","Mumbai","Delhi","Hyderabad","Pune","Chennai","Kolkata"
    };

    private static final int[] AVATAR_COLORS = {
        R.color.av0, R.color.av1, R.color.av2, R.color.av3, R.color.av4, R.color.av5,
        R.color.av6, R.color.av7, R.color.av8, R.color.av9, R.color.av10, R.color.av11
    };

    private static final String[][] DOMAIN_TAGS = {
        {"foodie","recipe","restaurant","chef","streetfood","foodreview","instafood","homecook","mealprep","foodphotography"},
        {"gym","workout","fitness","yoga","running","calisthenics","nutrition","wellness","bodybuilding","mindfulness"},
        {"unboxing","techreview","gadgets","ai","productivity","startup","coding","innovation","gadgetlover","cybersecurity"},
        {"ootd","streetwear","sustainable","thrift","ethnic","menswear","luxury","style","fashion","capsulewardrobe"},
        {"gaming","bgmi","valorant","indiegame","esports","mobilegaming","gamingsetup","retrogaming","streamer","gamer"},
        {"travel","solotravel","budgettravel","luxurytravel","roadtrip","culinarytravel","wanderlust","explore","adventure","backpacker"},
        {"skincare","makeup","beauty","affordable","drugstore","bridalmakeup","glam","naturalmakeup","skincareroutine","beautytips"}
    };

    private static final String[][] BIOS = {
        {
            "Food explorer & restaurant critic. Turning every meal into a story that makes people hungry.",
            "Home chef & recipe developer. Comfort food elevated to visual art.",
            "Street food hunter across India. Dhabas to rooftops, I cover it all.",
            "Pastry artist and food photographer. Visual storytelling that sells.",
            "Plant-based food creator on a mission to make vegan food delicious."
        },
        {
            "NASM certified trainer helping people build sustainable habits — no crash diets.",
            "Yoga instructor & mindfulness coach. Slow living, fast results.",
            "Powerlifter & nutrition coach turning fitness anxiety into confidence.",
            "Calisthenics athlete. Just a bar, the floor, and your bodyweight.",
            "Marathon runner & running coach. I make the grind look beautiful."
        },
        {
            "Gadget reviewer trusted by 600K+ techies for honest, no-BS opinions.",
            "Productivity & software reviews for everyday users without a CS degree.",
            "Startup & fintech creator. Building in public and taking you with me.",
            "Cybersecurity educator. Making complex topics digestible and urgent.",
            "AI tools reviewer. Helping creators and businesses work smarter."
        },
        {
            "Style curator making fashion accessible for every body type and budget.",
            "Sustainable fashion advocate. Thrift hauls, capsule wardrobes, conscious choices.",
            "Streetwear meets luxury — my aesthetic at the crossroads of art and fashion.",
            "Bridal & ethnic wear specialist. Documenting the richness of Indian fashion.",
            "Menswear editor and stylist. Sharp looks, sharp opinions."
        },
        {
            "Pro-level BGMI & Valorant player. Reviews, streams, and esports analysis.",
            "Indie game discoverer. I find hidden gems before they blow up.",
            "Gaming setup & peripheral specialist. The go-to for gear recommendations.",
            "Retro gaming collector and historian. Because classics never die.",
            "Mobile gaming creator. Proving that phone gaming is a real lifestyle."
        },
        {
            "Budget travel hacker. Finding 5-star experiences on hostel budgets.",
            "Luxury travel curator. Documenting resorts and experiences worth every rupee.",
            "Solo female traveler. Authentic stories from 45+ countries.",
            "Road trip specialist. India's highways through my lens.",
            "Culinary travel creator. Every destination through the food it serves."
        },
        {
            "Makeup artist & skincare educator. Honest reviews, no filter, no bias.",
            "Dermatologist-approved skincare content. Science-backed beauty advice.",
            "Affordable beauty specialist. Drugstore dupes and budget-friendly routines.",
            "Bridal makeup artist and beauty educator for brown skin tones.",
            "Minimalist beauty routine advocate. Less is genuinely more."
        }
    };

    private static List<Influencer> generate() {
        List<Influencer> list = new ArrayList<>();
        Random rnd = new Random(42); // fixed seed = deterministic data

        for (int i = 0; i < 500; i++) {
            String firstName = FIRST_NAMES[i % FIRST_NAMES.length];
            String lastName  = LAST_NAMES[i % LAST_NAMES.length];
            String name      = firstName + " " + lastName;
            String initials  = ("" + firstName.charAt(0) + lastName.charAt(0)).toUpperCase();

            int domainIdx = i % DOMAINS.length;
            String domain   = DOMAINS[domainIdx];
            String location = LOCATIONS[i % LOCATIONS.length];
            int colorRes    = AVATAR_COLORS[i % AVATAR_COLORS.length];

            // 5 tiers: nano / micro / mid / macro / mega
            int tier = i % 5;
            long followers;
            double engagement;
            switch (tier) {
                case 0: followers = 5000  + rnd.nextInt(15000);  engagement = 6.0 + rnd.nextDouble() * 6; break;
                case 1: followers = 20001 + rnd.nextInt(60000);  engagement = 4.5 + rnd.nextDouble() * 4.5; break;
                case 2: followers = 80001 + rnd.nextInt(220000); engagement = 3.0 + rnd.nextDouble() * 4; break;
                case 3: followers = 300001+ rnd.nextInt(700000); engagement = 1.5 + rnd.nextDouble() * 3; break;
                default:followers = 1000001+(long)(rnd.nextDouble()*4000000); engagement = 0.8 + rnd.nextDouble() * 1.7; break;
            }
            engagement = Math.round(engagement * 10) / 10.0;

            int basePrice = (int)((followers / 1000.0) * (25 + rnd.nextInt(55)));
            basePrice = Math.max(500, basePrice);
            int postPrice  = basePrice;
            int reelPrice  = (int)(basePrice * 1.85);
            int storyPrice = (int)(basePrice * 0.45);

            int deals = rnd.nextInt(26);
            boolean emailV  = rnd.nextDouble() > 0.25;
            boolean screenV = rnd.nextDouble() > 0.35;

            String[] dtags = DOMAIN_TAGS[domainIdx];
            List<String> tags = Arrays.asList(
                dtags[i % dtags.length],
                dtags[(i + 3) % dtags.length],
                dtags[(i + 6) % dtags.length]
            );

            String username = "@" + firstName.toLowerCase() + (10 + rnd.nextInt(89));
            String bio = BIOS[domainIdx][i % BIOS[domainIdx].length];

            list.add(new Influencer(
                i, name, initials, colorRes, domain, location,
                followers, engagement, postPrice, reelPrice, storyPrice,
                deals, emailV, screenV, tags, username, bio
            ));
        }
        return list;
    }
}
