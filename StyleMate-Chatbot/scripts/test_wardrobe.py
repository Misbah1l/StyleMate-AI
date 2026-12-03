from wardrobe_engine import StyleMateWardrobeEngine


print("\n================================")
print("   STYLEMATE WARDROBE ENGINE")
print("================================\n")

engine = StyleMateWardrobeEngine()

while True:

    print("\nChoose an option:")
    print("1. View My Wardrobe")
    print("2. Recommend an Outfit")
    print("3. Exit")

    choice = input("\nEnter choice: ").strip()

    if choice == "1":

        print("\n" + engine.get_wardrobe_summary())

    elif choice == "2":

        occasion = input(
            "\nEnter occasion (University, Casual, Office, Party) "
            "or press Enter for any occasion: "
        ).strip()

        print("\n" + engine.recommend_outfit(occasion or None))

    elif choice == "3":

        print("\nStyleMate: Goodbye!")
        break

    else:

        print("\nInvalid choice. Please try again.")