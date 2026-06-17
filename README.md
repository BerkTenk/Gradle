# Vulnerable Gradle Demo

Basit bir Java Gradle projesidir. Fortify veya benzeri SAST araçlarıyla eğitim/test amaçlı tarama yapmak için bilinçli olarak zafiyetli örnekler içerir.

## Çalıştırma

JDK ve Gradle kurulu bir ortamda:

```bash
gradle run
```

Fortify SCA ile örnek kullanım:

```bash
sourceanalyzer -b vulnerable-gradle-demo gradle clean build
sourceanalyzer -b vulnerable-gradle-demo -scan -f vulnerable-gradle-demo.fpr
```

## Bilinçli Zafiyetler

- SQL injection: `VulnerableService.buildLoginQuery` ve `executeSearch`
- Path traversal: `VulnerableService.readUserFile`
- OS command injection: `VulnerableService.runDiagnostics`
- Hardcoded secret: `DB_PASSWORD` ve `DES_KEY`
- Weak hash algorithm: `MD5`
- Weak encryption: `DES/ECB/PKCS5Padding`
- XML external entity risk: güvenli ayarları kapatılmamış `DocumentBuilderFactory`
- Insecure deserialization: `ObjectInputStream.readObject`
- Predictable random: parola sıfırlama kodu için `java.util.Random`
- Log injection riski: kullanıcı girdisinin log mesajına doğrudan eklenmesi

Bu zafiyetler gerçek sistemlerde kullanılmamalıdır; yalnızca SAST bulgu analizi ve raporlama pratiği içindir.
