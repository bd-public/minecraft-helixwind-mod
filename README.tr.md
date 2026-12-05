# Helixwild

Minecraft Java **26.1.2**, NeoForge **26.1.2.129**, Java **25**. Bir tohumdan protein çıkar, iki soyu çaprazla, kolonilerini farklı ortamlarda yetiştir. Sonuçlarını süreli etkilere veya sıvı mineral üreten bir sürüye dönüştürebilirsin.

![Kurulu saha istasyonu](docs/images/field-station.png)

## Bu bilgisayarda oyna

- **[PLAY_SMFT.cmd](PLAY_SMFT.cmd)** Eternity’nin kilitli modları ve tarifleriyle saha istasyonunu açar.
- **[PLAY_HELIXWILD.cmd](PLAY_HELIXWILD.cmd)** yalnız Helixwild ile aynı dünyayı açar.
- İkisi de bu projedeki NeoForge geliştirme istemcisini ve yerel Java/Gradle önbelleğini kullanır. Oyuncu adı `Dev` olur. İlk açılışta oyun dosyalarının hazırlanması biraz sürebilir. SMFT ve bağımsız oyun kayıtları sırasıyla `runs/play-smft/saves` ve `runs/play/saves` içindedir.
- Kendi Minecraft hesabınla oynamak için [bağımsız paketi](dist/Helixwild-0.1.0.mrpack) Prism Launcher’ın **Örnek ekle → İçe aktar** seçeneğiyle aç. Birleşik paketin harici modları SMFT kilidindeki indirme adreslerini kullanır. Başlatıcının ForgeCDN erişimini kısıtladığı kurulumlarda bu bilgisayardaki SMFT başlatıcısı hazır yerel dosyaları kullanır.
- Mevcut NeoForge dünyası için [mod JAR’ını](dist/helixwild-26.1.2-0.1.0.jar) istemci ve sunucunun `mods` klasörüne koy. SMFT prototipinin kurulu istemci ve sunucu kopyalarına ekleme zaten yapıldı.
- Paketlerdeki **Helixwild Field Station** bir yaratıcı deneme dünyasıdır. Hayatta kalma ilerleyişi için ana menüden yeni bir Survival dünyası oluştur. İlk girişte tıklanabilir bölüm dizinli **Helixwild Saha Atlası** gelir. SMFT’de 24, bağımsız oyunda 21 sayfa bulunur. Kaybedersen kitap + buğday tohumu ile tekrar yapabilirsin.

## İlk beş dakika

1. Ön sıranın solundaki **Protein İmbiği** hazır tohum ve şeker içerir. **Başlat** düğmesine bas. Üç saniye sonra sağdan iki protein al.
2. **Sarmal Tezgâhı** üzerinde A ve B’ye birer protein koy. C’ye lapis koyup deneyi başlat. İkinci çalıştırmada kızıltaş dene. Her filamenti **Soy Mikroskobu** A yuvasında ölç.
3. Tezgâhta A DNA + B DNA ile iki gen havuzu üret. Kuluçkada A gen havuzu + B kil topu ile hücre yetiştir. A hücre + B hücre ile iki çok hücreli koloni elde et.
4. İlk koloniyi **Seçilim Vivaryumu** A yuvasına koyup **Ek / al** düğmesine bas. B’ye buğday tohumu ve yanına yosun bloğu koy. Her on saniyede üç ailenin sayacı değişir. A’yı boş bırakıp aynı düğmeyle baskın aileden örnek al.
5. Sağdaki varilde deney malzemeleri ve örnekleyici var. Batıdaki ağılda iki donör, doğudaki ağılda sağılabilecek üç mineral ineği bulunur.

![Sarmal tezgâhının oyun içi ekranı](docs/images/helix-loom.png)

## Aletler ve enerji

| Alet | İşlem | Süre ve enerji |
|---|---|---|
| Protein İmbiği | Tohum, buğday veya yosun + şeker → 2 protein. Elmas sıkıştırma yalnız A yuvasında çalışır. | Protein 3 sn, sıkıştırma 4 sn, mekanik |
| Sarmal Tezgâhı | Proteinleri ipliğe, iplikleri havuza, donör örneklerini embriyoya dönüştürür. | Sırasıyla 400, 840, 2.000 FE |
| Soy Mikroskobu | A yuvasındaki numunenin dört özelliğini 0–100 aralığında gösterir. | Anlık, mekanik |
| Kuluçka Çekirdeği | Havuzdan hücre, hücreden koloni, iki koloniden yeni nesil, embriyodan buzağı kapsülü üretir. | Sırasıyla 960, 1.920, 2.600, 12.000 FE |
| Yankı Prizması | A hücre veya koloni, B katalizör, C 1–3 ışık taşı tozu. Kişisel kullanımlık yankı virüsü verir. | Doz başına 4 sn ve 640 FE |
| Seçilim Vivaryumu | Üç ailenin ortamda büyümesini, çaprazlanmasını, rekabetini ve açlıkta tükenmesini simüle eder. | Yerleşik popülasyon için 10 sn başına 200 FE |

Kuluçka çekirdeğine kuzey, güney, doğu ve batı yönlerinden **dört Oda Kaburgası**, üstüne **bir normal cam** koy. Alt yüz güç kablosuna açıktır. Elektrikli cihazların tamponu **24.000 FE**. Bir voltaik pil **2.400 FE** sağlar. Pil tarifi bir bakır külçesi, bir kızıltaş ve bir odun kömüründen iki pil verir. Girdileri üstten, pili yandan besleyebilir ve bitmiş ürünü alttan çekebilirsin. Bir kızıltaş darbesi bir deneyi başlatır.

## Deney defteri

**Kalıtım.** Her özellik iki ebeveynden ayrı ağırlıkla gelir. Rastgele sapma ve bazen daha büyük bir mutasyon görülür. C yuvasına konan katalizör bir özelliğe eğilim verir. Kızıltaş akı, tohum filiz, lapis gelgit, kuvars taş yönünde etkilidir. Modlu eşyaların da istikrarlı bir eğilimi vardır. Aynı malzemeleri kullandığında farklı bireyler elde edebilirsin. Her numune neslini, soy kodunu ve baskın özelliğini taşır.

**Popülasyon deneyi.** Aynı koloniyi iki vivaryuma ek. Birine bitişik su, diğerine ametist bloğu koy. Aynı yem ve enerjiyi ver. Birkaç döngü sonra baskın ailelerden numune al, gelgit ve taş puanlarını mikroskopta karşılaştır. Magma akı, yosun bloğu filiz ortamını seçer. Dış düzenleyici yoksa açık gündüz filizi, gece veya örtü taşı destekler. Ortama iyi uyum sağlayan aile daha hızlı büyür. Yoğunluk büyümeyi sınırlar. A boşken örnek almak en büyük aileden bir birey eksiltir.

**Yankı virüsleri.** Baskın özellik sırasıyla hız, yenilenme, suda nefes veya direnç verir. Doz 1, 2 veya 3 süreyi aynı oranda çarpar. Çok hücreli koloni süreyi uzatır. Koloniden çıkan baskın özellik 75’e ulaştığında etki II olur. Şişenin etiketi sonucu kullanmadan önce gösterir.

**Mineral sürüsü.** Örnekleyiciyle yetişkin ineklerden iki rolün örneğini topla. Tezgâhta A dişi örnek + B erkek örnek + C koloni bir embriyo verir. Kuluçkada A embriyo + B mineral genomu + C saman balyası ile kapsülü hazırla. Kapsülü açık zeminde kullan. Yetişkin mineral ineğini boş kovayla sağ. Ürün gerçekten akabilen, kovaya geri alınabilen ve NeoForge sıvı aktarımıyla boşaltılabilen bir sıvıdır. Dolu kovayı masada minerale dönüştürdüğünde boş kovayı geri alırsın.

![Üç mineral inek varyantı](docs/images/mineral-herd.png)

**Elmas ekonomisi.** İmbikte 10 elmas → 1 onluk, 10 onluk → 1 yüzlük, 10 yüzlük → 1 elmas genomu. İlk elmas genomunun bedeli **1.000 elmas**. Bakır ve zümrüt için kendi mineral bloğunu, bir proteini ve bir DNA ipliğini masada birleştir. Doğan sürü vanilla inekler gibi büyür ve ürer. Soyun taş özelliği yetişkin sağım aralığını 300 saniyeden 150 saniyeye kadar indirir.

## AgriCraft ve Kristal Yarasası • 1.1.0

**Tarla deneyi.** İki olgun ebeveynin arasındaki boş ürün çubuğunu ikinci çubukla çaprazlama çubuğuna çevir. Yavrunun genomlu AgriCraft tohumunu al. Sarmal Tezgâhında A’ya bu tohumu, B’ye protein koy ve C’yi boş bırak. 720 FE ile iki Tarla DNA’sı çıkar. Mikroskopta büyüme → akı, verim → filiz, doğurganlık → gelgit, güç → taş puanlarını oku. Her puan baskın alelin iki, çekinik alelin bir payıyla hesaplanır ve AgriCraft’ın yapılandırılmış sınırlarına göre 0–100 aralığına ölçeklenir. Bir tarla örneğini başka bir tarla veya laboratuvar DNA’sıyla çaprazlayabilirsin.

**Yeniden ekim.** A’ya sakladığın ikinci AgriCraft tohumunu, B’ye seçtiğin koloniyi, C’ye bal peteği koy. 1.600 FE ile bir ekilebilir tohum çıkar. Koloninin baskın özelliği tek bir çekinik aleli hedefe doğru en fazla bir basamak taşır. Örneğin filizi yüksek kolonide verim çifti 6/2 → 6/3 olabilir. Görünür verim 6 kalırken sonraki tarla nesillerine aktarılan alel değişir. Tür, diğer genler ve tohumun diğer bileşenleri korunur. Tohumun etiketinde önceki ve sonraki alel değerlerini görürsün.

**Kanatlı soy.** Kuluçkada A’ya koloni, B’ye ametist parçası, C’ye tatlı orman meyvesi koy. 2.400 FE ile bir Kristal Koza elde edilir. Kozayı boş alanda aç. Doğan Kristal Yarasası kendi canlı kaydına, piksel kaplamasına ve koloninin soyuna sahiptir. Yarasaya tatlı orman meyvesi verdiğinde bir ametist parçası alırsın. Koloninin taş puanına göre sonraki hasat 2–4 dakika sürer.

**Gelişimler.** Saha Atlası sekmesi, kuluçkaya kadar ana yolu ve ekoloji, yankı, mineral sürüsü, kristal yarasası ve tarla seçilimi dallarını gösterir. Bir simgenin üstüne gelerek malzemeyi ve yapacağın işlemi okuyabilirsin. Eski atlası sağ tıklamak güncel bölümleri açar.

[Oyundaki atlas](docs/images/field-atlas.png) · [Gelişim sekmesi](docs/images/field-advancements.png) · [AgriCraft bölümü](docs/images/field-selection.png) · [Kristal Yarasası](docs/images/crystal-bat.png)

## Teknik devir

AgriCraft portunun 26.1.2-4.0.3-alpha.2 JAR’ı derleme sırasında SMFT’nin yerel mod klasöründen okunur. Başka bilgisayarda Gradle’a `-PagriJar=/dosya/yolu/agricraft.jar` verilebilir. Bağımsız oyunun çalışma zamanında AgriCraft isteğe bağlıdır.

- Kaynaklar `src/main/java/dev/helix` altında. Özgün modeller ve piksel görselleri `tools/art.py`, tarifler `tools/content.py` ile tekrar üretilebilir. Üretilmiş kaynaklar JAR’a dahildir.
- Java 25 ile `gradlew.bat build` dağıtım JAR’ını üretir. `gradlew.bat -PgameTests runGameTestServer` bağımsız oyun testlerini çalıştırır. SMFT bütünleşme deneyi `runs/smft-test` içindeki doğrulanmış SMFT kopyasıyla `-PsmftTest` kullanır.
- `tools/release.py` iki MRPACK üretir. Örnek kayıt kaynağı `runs/exhibit/saves/Helixwild Field Station` klasörüdür. Temiz çalışma alanında `gradlew.bat -PdemoBuild runClient` yalnız bu deney için yeni dünyayı üretir. `python -B tools/release.py --install-smft` JAR’ı yerel SMFT kilidine ve çalışma profillerine işler.
- [Dağıtım SHA-256 değerleri](dist/SHA256SUMS.txt)
