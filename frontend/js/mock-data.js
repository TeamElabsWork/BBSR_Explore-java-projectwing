/**
 * Temporary mock dataset for Bhubaneswar venues.
 * Mirrors the planned Spring Boot DTO fields so switching to live APIs is seamless.
 */
const MOCK_CATEGORIES = [
  "Cafés and restaurants",
  "Street food outlets",
  "Parks and gardens",
  "Temples and heritage sites",
  "Tourist attractions",
  "Study spaces and libraries",
  "Shopping destinations",
  "Entertainment and recreational venues",
  "Lesser-known local attractions"
];

const MOCK_PLACES = [
  {
    id: 1,
    name: "Lingaraj Temple",
    category: "Temples and heritage sites",
    area: "Old Town, Bhubaneswar",
    description: "11th-century Kalinga architectural landmark dedicated to Lord Shiva, surrounded by ancient shrines and Bindusagar Lake.",
    minBudget: 0,
    maxBudget: 100,
    rating: 4.8,
    reviewCount: 420,
    openingHours: "05:00 AM – 09:00 PM",
    isOpenNow: true,
    straightLineDistanceKm: 4.2,
    moodTags: ["peaceful", "heritage", "spiritual"],
    amenities: ["Shoe Stand", "Guided Tours", "Parking"],
    wheelchairAccessible: false,
    isTrending: true,
    isHiddenGem: false,
    imageUrl: ""
  },
  {
    id: 2,
    name: "Ekamra Kanan Botanical Gardens",
    category: "Parks and gardens",
    area: "Nayapalli, Bhubaneswar",
    description: "Expansive lakeside garden with rose beds, walking trails, cactus house, and quiet picnic lawns ideal for morning or evening walks.",
    minBudget: 30,
    maxBudget: 100,
    rating: 4.5,
    reviewCount: 215,
    openingHours: "05:30 AM – 07:30 PM",
    isOpenNow: true,
    straightLineDistanceKm: 3.1,
    moodTags: ["peaceful", "nature", "group-friendly"],
    amenities: ["Parking", "Restrooms", "Walking Track"],
    wheelchairAccessible: true,
    isTrending: true,
    isHiddenGem: false,
    imageUrl: ""
  },
  {
    id: 3,
    name: "Bococa Café",
    category: "Cafés and restaurants",
    area: "Patia, Bhubaneswar",
    description: "Cozy student-friendly café near KIIT Road serving specialty coffee, pastas, and quiet corners with power sockets.",
    minBudget: 250,
    maxBudget: 600,
    rating: 4.4,
    reviewCount: 164,
    openingHours: "10:00 AM – 10:30 PM",
    isOpenNow: true,
    straightLineDistanceKm: 6.8,
    moodTags: ["casual", "study-friendly", "hangout"],
    amenities: ["Wi-Fi", "Power Outlets", "Air Conditioned"],
    wheelchairAccessible: true,
    isTrending: true,
    isHiddenGem: false,
    imageUrl: ""
  },
  {
    id: 4,
    name: "Shahid Nagar Khau Galli",
    category: "Street food outlets",
    area: "Shahid Nagar, Bhubaneswar",
    description: "Bustling evening food lane famous for Dahibara Aloodum, momos, rolls, and budget-friendly snacks for college students.",
    minBudget: 40,
    maxBudget: 180,
    rating: 4.6,
    reviewCount: 310,
    openingHours: "04:00 PM – 10:30 PM",
    isOpenNow: true,
    straightLineDistanceKm: 2.0,
    moodTags: ["lively", "budget", "quick-bite"],
    amenities: ["Takeaway", "Street Parking"],
    wheelchairAccessible: false,
    isTrending: true,
    isHiddenGem: false,
    imageUrl: ""
  },
  {
    id: 5,
    name: "Deraz Dam & Chandaka Fringe Viewpoint",
    category: "Lesser-known local attractions",
    area: "Mendasal / Chandaka Edge",
    description: "Quiet forest-fringed reservoir popular among early-morning cyclists and photography enthusiasts looking to escape city traffic.",
    minBudget: 0,
    maxBudget: 50,
    rating: 4.7,
    reviewCount: 38,
    openingHours: "06:00 AM – 05:30 PM",
    isOpenNow: true,
    straightLineDistanceKm: 14.5,
    moodTags: ["peaceful", "scenic", "offbeat"],
    amenities: ["Open Parking"],
    wheelchairAccessible: false,
    isTrending: false,
    isHiddenGem: true,
    imageUrl: ""
  },
  {
    id: 6,
    name: "Harekrushna Mahtab State Library",
    category: "Study spaces and libraries",
    area: "Sachivalaya Marg, Unit-4",
    description: "Spacious public reading rooms and reference archives offering calm study spaces for exam aspirants and researchers.",
    minBudget: 0,
    maxBudget: 50,
    rating: 4.5,
    reviewCount: 74,
    openingHours: "08:00 AM – 08:00 PM",
    isOpenNow: true,
    straightLineDistanceKm: 1.8,
    moodTags: ["peaceful", "focused", "study-friendly"],
    amenities: ["Quiet Zone", "Reading Desks", "Restrooms", "Parking"],
    wheelchairAccessible: true,
    isTrending: false,
    isHiddenGem: false,
    imageUrl: ""
  },
  {
    id: 7,
    name: "Dhauli Shanti Stupa",
    category: "Tourist attractions",
    area: "Dhauli Hills, Daya River Bank",
    description: "Historic hilltop peace pagoda overlooking the Daya River and Ashokan rock edicts, especially scenic around sunset.",
    minBudget: 0,
    maxBudget: 100,
    rating: 4.7,
    reviewCount: 512,
    openingHours: "06:00 AM – 08:00 PM",
    isOpenNow: true,
    straightLineDistanceKm: 8.9,
    moodTags: ["peaceful", "heritage", "scenic"],
    amenities: ["Parking", "Viewpoint", "Light & Sound Show"],
    wheelchairAccessible: true,
    isTrending: true,
    isHiddenGem: false,
    imageUrl: ""
  },
  {
    id: 8,
    name: "Ekamra Haat",
    category: "Shopping destinations",
    area: "Unit-3, Near Ram Mandir",
    description: "Open-air Odisha handloom and handicraft village featuring Pattachitra art, Sambalpuri weaves, and regional Odia food stalls.",
    minBudget: 100,
    maxBudget: 1500,
    rating: 4.4,
    reviewCount: 289,
    openingHours: "10:00 AM – 09:30 PM",
    isOpenNow: true,
    straightLineDistanceKm: 1.4,
    moodTags: ["cultural", "shopping", "group-friendly"],
    amenities: ["Food Court", "Restrooms", "Parking"],
    wheelchairAccessible: true,
    isTrending: false,
    isHiddenGem: false,
    imageUrl: ""
  },
  {
    id: 9,
    name: "Shikharchandi Hilltop Trail",
    category: "Lesser-known local attractions",
    area: "Infocity / Patia Ridge",
    description: "Short rocky hill climb overlooking northern Bhubaneswar with a peaceful hilltop shrine and breezy sunset views.",
    minBudget: 0,
    maxBudget: 50,
    rating: 4.6,
    reviewCount: 49,
    openingHours: "05:30 AM – 06:30 PM",
    isOpenNow: true,
    straightLineDistanceKm: 8.1,
    moodTags: ["active", "scenic", "offbeat"],
    amenities: ["Two-Wheeler Parking"],
    wheelchairAccessible: false,
    isTrending: false,
    isHiddenGem: true,
    imageUrl: ""
  }
];

const MOCK_REVIEWS = {
  1: [
    {
      id: 101,
      author: "Ananya Mohanty",
      rating: 5,
      visitType: "Morning Heritage Walk",
      date: "2026-11-18",
      comment: "Stunning Kalinga stonework. Reach before 7:30 AM to avoid crowds and enjoy the calm atmosphere near Bindusagar."
    },
    {
      id: 102,
      author: "Rohan Das",
      rating: 4,
      visitType: "Family Visit",
      date: "2026-10-29",
      comment: "Well-organized shoe stands and helpful guides outside the main gate. Carry socks since the stone courtyard warms up by noon."
    }
  ],
  2: [
    {
      id: 103,
      author: "Sneha Patnaik",
      rating: 5,
      visitType: "Evening Stroll",
      date: "2026-11-24",
      comment: "Best green escape inside the city. The lakeside walking track and rose garden are super clean and peaceful."
    },
    {
      id: 104,
      author: "Arjun Nayak",
      rating: 4,
      visitType: "Group Picnic",
      date: "2026-11-05",
      comment: "Affordable entry fee and plenty of shaded benches. Great spot to unwind with friends on weekends."
    }
  ],
  3: [
    {
      id: 105,
      author: "Priyanshu Sahoo",
      rating: 5,
      visitType: "Study & Coffee",
      date: "2026-11-27",
      comment: "Reliable Wi-Fi, plug points near the corner tables, and great iced lattes. Ideal for working on college projects."
    },
    {
      id: 106,
      author: "Meera Mishra",
      rating: 4,
      visitType: "Casual Hangout",
      date: "2026-11-12",
      comment: "Cozy vibe right off KIIT Road. White sauce pasta and cold brew are worth trying."
    }
  ],
  4: [
    {
      id: 107,
      author: "Subham Panda",
      rating: 5,
      visitType: "Evening Street Food",
      date: "2026-11-30",
      comment: "Unbeatable student prices! Try the steamed chicken momos and spicy rolls around 7 PM when the lane comes alive."
    }
  ],
  5: [
    {
      id: 108,
      author: "Debashish Rout",
      rating: 5,
      visitType: "Sunrise Ride",
      date: "2026-11-15",
      comment: "True hidden gem on the Chandaka edge. Zero city noise and misty views over the reservoir at dawn."
    }
  ],
  6: [
    {
      id: 109,
      author: "Ipsita Behera",
      rating: 5,
      visitType: "Exam Prep",
      date: "2026-11-21",
      comment: "Pin-drop silence in the reading hall and huge reference collection. Best free study space in Unit-4."
    }
  ],
  7: [
    {
      id: 110,
      author: "Karthik Swain",
      rating: 5,
      visitType: "Sunset Visit",
      date: "2026-11-19",
      comment: "Panoramic view of the Daya River valley at sunset. Stay for the evening light-and-sound show if you have time."
    }
  ],
  8: [
    {
      id: 111,
      author: "Ritika Rath",
      rating: 4,
      visitType: "Handicraft Shopping",
      date: "2026-11-08",
      comment: "Great place to pick up Pattachitra paintings and handloom gifts, followed by authentic Odia thali at the food court."
    }
  ],
  9: [
    {
      id: 112,
      author: "Aditya Tripathy",
      rating: 5,
      visitType: "Short Trek",
      date: "2026-11-26",
      comment: "Quick 15-minute climb near Infocity with a cool breeze and sweeping view over Patia."
    }
  ]
};
