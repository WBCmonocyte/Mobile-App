"""Generate a transactional MySQL import from the reviewed Hanoi CSV."""
import csv
import re
import sys
from pathlib import Path

SPORTS = {
    "Cầu lông": ("cl", "BADMINTON", "court_cau_long", 80000, "Sân số 1"),
    "Pickleball": ("pb", "PICKLEBALL", "court_pickleball", 150000, "Sân P1"),
}


def quote(value):
    if isinstance(value, (float, int)):
        return str(value)
    return "'" + value.replace("'", "''") + "'"


def insert(table, columns, values):
    data = ", ".join(map(quote, values))
    print(f"INSERT INTO {table} ({columns}) SELECT {data} FROM DUAL WHERE @new_venue;")


def generate(rows):
    seen = set()
    print("SET NAMES utf8mb4;")
    print("SET SESSION sql_mode = 'STRICT_ALL_TABLES,NO_BACKSLASH_ESCAPES';")
    print("START TRANSACTION;")
    for row in rows:
        uid, sport = row["id"], row["sport_type"]
        code, field_type, image, price, label = SPORTS[sport]
        lat, lng = float(row["latitude"]), float(row["longitude"])
        if uid in seen or not (20.4 < lat < 21.5 and 105.2 < lng < 106.2):
            raise ValueError(uid)
        seen.add(uid)
        if row["action"] == "coordinates":
            print(f"UPDATE courts SET latitude={lat}, longitude={lng} "
                  f"WHERE id={quote(uid)} AND sport_type={quote(sport)} AND city='Hà Nội' "
                  "AND latitude IS NULL AND longitude IS NULL;")
            continue
        if row["action"] != "insert" or not re.fullmatch(f"hn_l_{code}_[0-9a-f]{{16}}", uid):
            raise ValueError(uid)
        print(f"SET @new_venue = NOT EXISTS (SELECT 1 FROM courts WHERE id={quote(uid)});")
        insert("courts", "id,name,address,city,district,sport_type,latitude,longitude,"
               "image_res_name,price_per_hour,morning_price,afternoon_price,evening_price,rating,review_count",
               [uid, row["name"], row["address"], "Hà Nội", row["district"], sport,
                lat, lng, image, price, price, price, price, 0, 0])
        resource = uid + ":g1"
        insert("court_resources", "id,court_id,name,description",
               [resource, uid, label, "Sân mô phỏng để thử đặt lịch"])
        insert("court_fields", "id,court_id,field_type,field_label,field_detail,resource_keys,is_active",
               ["f_" + uid + "_1", uid, field_type, label, sport + " (Sân 1)", resource, 1])
    print("COMMIT;")


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    with Path(__file__).with_name("hanoi_racket_venues.csv").open(encoding="utf-8-sig", newline="") as f:
        generate(csv.DictReader(f))
