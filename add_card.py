import google.cloud.firestore as firestore

db = firestore.Client.from_service_account_json("serviceAccountKey.json")

# ===== THÊM LÁ BÀI MỚI Ở ĐÂY =====
# Sửa thông tin bên dưới rồi chạy: python3 add_card.py

new_cards = [
    {
        "id": 22,
        "name": "Ace of Wands",
        "essence": "Inspiration",
        "message": "A spark of creative energy ignites your path. Seize this moment of inspiration.",
        "imageUrl": ""
    },
    # Thêm lá khác ở đây, ví dụ:
    # {
    #     "id": 23,
    #     "name": "Two of Wands",
    #     "essence": "Planning",
    #     "message": "The world is in your hands. Make bold plans for the future.",
    #     "imageUrl": ""
    # },
]

for card in new_cards:
    doc_id = f"card_{card['id']:02d}"
    db.collection("tarot_cards").document(doc_id).set(card)
    print(f"✅ Đã thêm: {card['name']} (id: {card['id']})")

print(f"\n🎉 Đã thêm {len(new_cards)} lá bài mới!")
