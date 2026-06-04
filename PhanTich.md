# Vận dụng cơ bản: Token hết hạn sớm - Vấn đề Access Token

# Phần 1. Phân tích logic

Trong lớp `TokenService`, thời gian sống của Access Token được cấu hình như sau:

```java
private final long ACCESS_TOKEN_EXPIRATION_MS =
        TimeUnit.SECONDS.toMillis(30);
```

Dòng lệnh trên chuyển đổi 30 giây sang mili giây.

Khi tạo Access Token:

```java
Date expiryDate = new Date(
        now.getTime() + ACCESS_TOKEN_EXPIRATION_MS
);
```

thời điểm hết hạn của token sẽ bằng thời điểm hiện tại cộng thêm 30 giây.

Do đó sau khoảng 30 giây kể từ lúc đăng nhập, token sẽ hết hạn. Khi người dùng tiếp tục gửi yêu cầu đến hệ thống, phương thức:

```java
validateToken(token)
```

sẽ trả về `false` vì token không còn hợp lệ.

### Nguyên nhân

Yêu cầu nghiệp vụ quy định Access Token phải có thời hạn 15 phút để vừa đảm bảo bảo mật vừa không ảnh hưởng trải nghiệm người dùng.

Tuy nhiên trong mã nguồn lại cấu hình thời gian sống chỉ là 30 giây:

```java
TimeUnit.SECONDS.toMillis(30)
```

Điều này khiến người dùng liên tục phải đăng nhập lại sau mỗi 30 giây sử dụng ứng dụng.

---

# Phần 2. Sửa lỗi

Thay đổi thời gian hết hạn từ 30 giây thành 15 phút:

```java
private final long ACCESS_TOKEN_EXPIRATION_MS =
        TimeUnit.MINUTES.toMillis(15);
```

### TokenService sau khi sửa

```java
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class TokenService {

    private final String SECRET_KEY = "superSecretKey";

    private final long ACCESS_TOKEN_EXPIRATION_MS =
            TimeUnit.MINUTES.toMillis(15);

    public String generateAccessToken(String username) {

        Date now = new Date();
        Date expiryDate = new Date(
                now.getTime() + ACCESS_TOKEN_EXPIRATION_MS
        );

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(SECRET_KEY)
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
```

---

# Phần 3. Kiểm tra kết quả

Tạo lớp Main để kiểm tra thời gian hết hạn:

```java
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class Main {

    public static void main(String[] args) {

        Date now = new Date();

        long expirationMs = TimeUnit.MINUTES.toMillis(15);

        Date expiryDate = new Date(now.getTime() + expirationMs);

        System.out.println("Thời gian hiện tại: " + now);
        System.out.println("Thời gian hết hạn: " + expiryDate);

        long diffMinutes =
                (expiryDate.getTime() - now.getTime()) / 1000 / 60;

        System.out.println("Token hết hạn sau: "
                + diffMinutes + " phút");
    }
}
```

### Kết quả mong đợi

```text
Token hết hạn sau: 15 phút
```

---

# Kết luận

Nguyên nhân người dùng phải đăng nhập lại liên tục là do Access Token được cấu hình hết hạn sau 30 giây thay vì 15 phút theo yêu cầu nghiệp vụ.

Sau khi thay đổi:

```java
TimeUnit.MINUTES.toMillis(15)
```

Access Token sẽ có thời hạn chính xác là 15 phút, đáp ứng yêu cầu của hệ thống và cải thiện trải nghiệm người dùng.
