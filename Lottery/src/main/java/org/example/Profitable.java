package org.example;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.*;
import java.io.IOException;
import java.util.*;

public class Profitable {
	private String date;
	private String drawNumbers;
	private String std;
	private String mean;
	private String six;
	private String five;
	private String four;
	private String tree;

	//todo: ✅ 13.07.25 - Обмисли класа как да ги имплементираш
	//                     Трябва ти метод който намира кои числа се срещат 1 път, 2 път, 3 пъти и т.н.

	public static void main(String[] args) throws IOException {

		// Работещ път: последният тираж от публичната GitHub емисия (без блокиране).
		System.out.println(lastOfficialFromFeed());

		// Спряно: пътят през info.toto.bg е блокиран от Radware и залива с шум.
		// System.out.println(getLastOfficialProfitInfo());

//		printStatisticProfitableInfo(data, 21, 15);
//
//		System.out.println();
//		Map<String, String> res = allProfitInfo(urls);
//		for (Map.Entry<String, String> entry : res.entrySet()) {
//			System.out.println(entry.getKey() + ": " + "\n" + entry.getValue());
//		}
//
		// System.out.println(totalProfitDraw(allProfitInfo(profitUrl())));
//		plotProfitStd();
		// System.out.println(profitInformation());
//		List<Double> std = getStdFromProfitSeries(data);
//		std.forEach(System.out::println);
//		Print.profitInfo();
//        Print.lastDrawProfitInfo(getLastOfficialProfitInfo());
	}

	/**
	 * Извлича списък с всички налични URL адреси на тиражи от страницата на Тото 6 от 49.
	 *
	 * <li> Методът използва библиотеката Jsoup за свързване към официалната страница на резултатите.
	 * След успешна връзка парсва HTML съдържанието и селектира всички елементи
	 * от навигационното меню, които съдържат линкове към различни тиражи.</li>
	 *
	 * <li>Основна роля:
	 * - Играе ролята на генератор на входни линкове към отделните архивирани тиражи.</li>
	 *
	 * <li>Ваимодействие:
	 * - Предоставя изход, който служи като входен параметър за метода profitableDigits.
	 * - Ако страницата не е достъпна, се отпечатва съобщение за грешка и се връща празен списък.</li>
	 *
	 * @return Списък с HTML елементи (тип Element), съдържащи URL адресите на отделните тиражи.
	 */
	static List<Element> profitUrl() {
		List<Element> profitableURL = new ArrayList<>();

		Document doc = fetch("https://info.toto.bg/results/6x49");
		if (doc == null) {
			return profitableURL; // няма достъп или CAPTCHA — връщаме празно
		}

		// Избираме връзките към тиражите по адрес, а не по клас на менюто.
		// Класовете се менят при обновяване на сайта, а адресът остава траен.
		Elements urlList = doc.select("a[href*=\"/results/6x49/\"]");

		// Махаме повторенията, като пазим реда от страницата (най-нов най-отгоре).
		Set<String> seen = new HashSet<>();
		for (Element link : urlList) {
			if (seen.add(link.absUrl("href"))) {
				profitableURL.add(link);
			}
		}
		return profitableURL;
	}

	static List<Element> profitUrl1() {
		final String url = "https://info.toto.bg/results/6x49";
		final String ua = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

		try {
			Document doc = Jsoup.connect(url)
					.userAgent(ua)
					.referrer("https://www.google.com/")
					.header("Accept-Language", "bg-BG,bg;q=0.9,en-US;q=0.8,en;q=0.7")
					.timeout(15_000)
					.followRedirects(true)
					.get();

			if (isCaptchaPage(doc)) {
				// блокирано (CAPTCHA) — методът връща празно по-долу
				return List.of();
			}

			// по-стабилно: взимаме всички линкове от това меню, без „disabled“
			Elements urlList = doc.select("ul.dropdown-menu-right li:not(.disabled) a[href]");
			return new ArrayList<>(urlList);

		} catch (IOException e) {
			System.err.println("❌ Няма достъп до сайта: " + url);
			return List.of();
		}
	}

	// Единен браузър подпис за всички заявки към сайта.
	private static final String UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
			+ "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";

	/**
	 * Сваля страница с браузър подпис и заглавки.
	 * Връща null при липса на достъп или при върната CAPTCHA страница, вместо да хвърля.
	 */
	private static Document fetch(String url) {
		try {
			Document doc = Jsoup.connect(url)
					.userAgent(UA)
					.referrer("https://www.google.com/")
					.header("Accept-Language", "bg-BG,bg;q=0.9,en-US;q=0.8,en;q=0.7")
					.timeout(15_000)
					.followRedirects(true)
					.get();
			if (isCaptchaPage(doc)) {
				return null; // блокирано — извикващият метод решава тихо какво следва
			}
			return doc;
		} catch (IOException e) {
			return null; // няма достъп — тихо, без червен шум
		}
	}

	private static boolean isCaptchaPage(Document page) {
		String title = page.title();
		if (title != null && title.toLowerCase(Locale.ROOT).contains("captcha")) return true;

		String html = page.outerHtml();
		return html.contains("Radware Page Verifying your browser")
				|| html.contains("Radware Captcha Page")
				|| html.contains("captcha.perfdrive.com")
				|| html.contains("cdn.perfdrive.com");
	}


	/**
	 * Извлича печелившите числа от всеки линк към конкретен тираж.
	 *
	 * <li> За всеки подаден HTML елемент от списъка (който съдържа абсолютен линк към страница с резултати),
	 * методът:
	 * - свързва се с тази страница;
	 * - селектира числата от резултатите;
	 * - селектира датата на тиража;
	 * - добавя двойка (дата → числа) към изходната map структура.</li>
	 *
	 * <li> Основна роля:
	 * - Парсва съдържанието на отделните тиражни страници и извлича конкретните резултати от всяка една.</li>
	 *
	 * <li>Взаимодействие:
	 * - Използва резултатите от profitableUrl() за вход.
	 * - Връща Map, която се използва за статистическа обработка или визуализация на данни.</li>
	 *
	 * <li> При грешка:
	 * - Отпечатва съобщение и връща (възможно непълна) структура с вече събраните резултати.
	 *
	 * @param profitableURLList списък с HTML елементи, съдържащи URL адресите на отделните тиражи
	 * @return Сортирана (по дата) map структура, където ключът е датата на тиража, а стойността — печелившите числа.</li>
	 */
	static Map<String, String> profitableSeries(List<Element> profitableURLList) {
		Map<String, String> dateDrow = new LinkedHashMap<>();
		for (Element url : profitableURLList) {
			String thisUrl = url.absUrl("href");
			Document sampleUrl = fetch(thisUrl);
			if (sampleUrl == null) {
				continue; // блокиран или недостъпен тираж — прескачаме, без да чупим останалите
			}
			Elements draw = sampleUrl.select("div.col-sm-6.text-right.nopadding span.ball-white");
			Elements date = sampleUrl.select("h2.tir_title");
			// Пазим само тиражите, за които има и дата, и числа.
			if (!date.text().isEmpty() && !draw.text().isEmpty()) {
				dateDrow.put(date.text(), draw.text());
			}
		}
		return dateDrow;
	}

	/**
	 * Извлича и структурира подробна таблична информация за всеки архивиран тираж от подадените URL адреси.
	 *
	 * <li>Основна роля:
	 * - Методът реализира обобщена агрегация на всички налични числови и текстови данни, публикувани на страниците
	 * на отделните тиражи (напр. печеливши числа, групи, суми, броеве печалби, джакпоти и т.н.).
	 * - Извлича както мета-информация (датата на тиража), така и табличното съдържание под нея.</li>
	 * <p>
	 * Вътрешна логика:
	 * <ol>
	 *   <li>Свързва се с всяка страница по подадения URL (Jsoup).</li>
	 *   <li>Извлича HTML таблица с CSS селектор "table", след това селектира редовете ("tr").</li>
	 *   <li>Пропуска заглавния ред (index 0).</li>
	 *   <li>За всеки ред събира текстовото съдържание на клетките ("td") и го добавя към StringBuilder.</li>
	 *   <li>В края добавя обобщена стойност към map структура с ключ – датата на тиража, и стойност – всички таблици като текст.</li>
	 * </ol>
	 *
	 * <li> Взаимодействие:
	 * - Използва вход, който обикновено е резултат от метода {@code profitableUrl()}.
	 * - Подходящ за по-нататъшна визуализация, експортиране или аналитична обработка.</li>
	 *
	 * <li>При грешка:
	 * - Не хвърля при блокиран или недостъпен тираж — прескача го и връща вече събраните данни.</li>
	 *
	 * @param profitableURLList Списък от {@code Element} обекти, които съдържат абсолютни адреси на тиражни страници.
	 *                          Обикновено тези елементи са генерирани чрез парсване на страницата с архиви на Тото 6 от 49.
	 * @return Сортирана map структура (по дата на тиража), в която:
	 * <ul>
	 *   <li>ключът е текстовото представяне на датата,</li>
	 *   <li>стойността е текстов dump на таблицата от конкретния тираж.</li>
	 * </ul>
	 */
	static Map<String, String> allProfitInfo(List<Element> profitableURLList) {
		StringBuilder stb;
		Map<String, String> dateProfitSeriesInfo = new TreeMap<>();
		for (Element url : profitableURLList) {
			String thisUrl = url.absUrl("href");
			Document sample = fetch(thisUrl);
			if (sample == null) {
				continue; // блокиран или недостъпен тираж — прескачаме
			}
			Elements table = sample.select("table");
			Elements date = sample.select("h2.tir_title");
			Elements cols = table.select("tr");

			stb = new StringBuilder();
			for (int i = 0; i < cols.size(); i++) {
				if (i == 0) continue;
				Elements row = cols.get(i).select("td");
				String profitSeries = row.text();
				stb.append(profitSeries).append("\n");
			}
			stb.append("\n");
			if (!date.text().isEmpty()) {
				dateProfitSeriesInfo.put(date.text(), stb.toString());
			}
		}
		return dateProfitSeriesInfo;
	}

	static List<String> totalProfitDraw(Map<String, String> profitableInfo) {
		List<String> profit = new ArrayList<>();
		for (Map.Entry<String, String> entry : profitableInfo.entrySet()) {
			String[] lineData = entry.getValue().split(" ");
			if (!lineData[2].equals("0")) {
				profit.add(entry.getKey());
			}
		}
		return profit;
	}


	/**
	 * Преобразува текстово представени числови редове в списък от цели числа.
	 *
	 * <li>Архитектурна роля:
	 * - Методът служи за трансформация на извлечените данни от тиражи (във вид на String редове)
	 * към машинно обрабатваем вид — списъци от цели числа (Integer).
	 * - Тази трансформация е критична стъпка за всяка форма на статистическа обработка,
	 * например: намиране на стандартно отклонение, честота на срещане, корелация и т.н.</li>
	 * <p>
	 * Логика и поведение:
	 * <ol>
	 *   <li>Методът приема map, в който ключовете обикновено са дати на тиражи, а стойностите са
	 *   списъци от печеливши числа, представени като един ред текст.</li>
	 *   <li>Всеки ред се разделя по интервал и се преобразува към Integer.</li>
	 *   <li>Неуспешни конверсии се хващат чрез {@code NumberFormatException}, като числото се игнорира,
	 *   а грешката се логва в конзолата.</li>
	 *   <li>Всяка редица от цели числа се добавя като отделен списък в общ списък от списъци.</li>
	 * </ol>
	 *
	 * <li>Взаимодействие:
	 * - Използва се като вход в методи, които работят със статистика (напр. изчисления на стандартни отклонения).
	 * - Може да се използва и за извеждане на графика, трендове или други визуализации, базирани на числовите данни.</li>
	 *
	 * <li>Устойчивост:
	 * - Грешки в формата на числата не прекъсват изпълнението — всяка невалидна стойност се пропуска.
	 * - Подходящ за работа с данни от несигурен източник (напр. уеб парсинг), при които има риск от шум в редовете.</li>
	 *
	 * @param profitSeries Map структура, в която:
	 *                     <ul>
	 *                       <li>ключовете са идентификатори (напр. дати или номера на тиражи),</li>
	 *                       <li>стойностите са текстови редове с числа, разделени с интервали.</li>
	 *                     </ul>
	 * @return Списък от списъци с цели числа, където всяка вътрешна колекция съответства на един ред от входа.
	 */
	private static List<List<Integer>> getIntSeries(Map<String, String> profitSeries) {
		List<List<Integer>> intSeries = new ArrayList<>();
		for (Map.Entry<String, String> el : profitSeries.entrySet()) {
			// 16 17 20 23 34 40
			String line = el.getValue().trim();
			// Разделяме по всеки не-цифров знак (интервал, запетая и подобни).
			String[] tmpLine = line.split("\\D+");
			List<Integer> tmpInt = new ArrayList<>();

			for (String s : tmpLine) {
				if (s.isEmpty()) {
					continue; // прескачаме празните части, напр. в началото след запетая
				}
				try {
					tmpInt.add(Integer.parseInt(s));
				} catch (NumberFormatException e) {
					System.out.println("404: getIntSeries(): Не мога да парсна числото: " + s);
				}
			}
//			System.out.println();
			intSeries.add(tmpInt);
		}
//		System.out.println();
		return intSeries;
	}

	static List<Double> getStdFromProfitSeries(Map<String, String> profitSeries) {
		List<Double> stds = new ArrayList<>();
		List<List<Integer>> tmpInt = getIntSeries(profitSeries);

		for (List<Integer> series : tmpInt) {
			double thisStd = Std.stdOfRowD(series);
			stds.add(thisStd);
		}
		return stds;
	}

	static List<Double> getMeanFromProfitSeries(Map<String, String> profitSeries) {
		List<Double> means = new ArrayList<>();
		List<List<Integer>> tmpInt = getIntSeries(profitSeries);
		System.out.println();

		for (List<Integer> series : tmpInt) {
			double thisMean = Std.mean(series);
			means.add(thisMean);
		}
		return means;
	}

	/**
	 * Извежда в конзолата пълна обобщена информация за всяка записана числова серия,
	 * включително стойностите на стандартното отклонение и средната стойност, форматирани и подравнени.
	 *
	 * <li>Архитектурна роля:
	 * - Методът действа като крайна точка за представяне на резултати от статистическа обработка,
	 * комбинирайки данните от входен map с изчислените метрики `std` и `mean`.
	 * - Осигурява ясно и визуално подравнено представяне за по-лесен анализ от потребителя (или системата).</li>
	 * <p>
	 * Функционална логика:
	 * <ul>
	 *   <li>Получава map от данни, като ключът е идентификатор (напр. дата), а стойността — числова серия като текст.</li>
	 *   <li>Съответно за всяка серия се извличат изчислени стойности на стандартно отклонение и средна стойност.</li>
	 *   <li>С помощта на параметрите {@code cntStdSpace} и {@code cntMeanSpace} се изчисляват отстояния
	 *       за подравняване спрямо дължината на текста.</li>
	 *   <li>Всеки ред се отпечатва в конзолата със следната структура:
	 *       <pre>
	 *         ДАТА: СЕРИЯ std: XX.XX    mean: XX.XX
	 *       </pre>
	 *   </li>
	 * </ul>
	 *
	 * <li>Взаимодействие:
	 * - Използва резултатите от методи като {@code getStdFromProfitSeries(...)} и {@code getMeanFromProfitSeries(...)}.
	 * - Методът не връща стойност – служи изцяло за визуализация на обработените данни.</li>
	 * <p>
	 * Параметри:
	 *
	 * @param data         входен map с оригинални серии – дата -> серия (като String)
	 * @param cntStdSpace  задава желаната ширина на колоната за std
	 * @param cntMeanSpace задава желаната ширина на колоната за mean
	 */
	static void printStatisticProfitableInfo(Map<String, String> data, int cntStdSpace, int cntMeanSpace) {
		List<Double> std = getStdFromProfitSeries(data);
		List<Double> mean = getMeanFromProfitSeries(data);
		int idx = 0;

		// (spaceCnt = const - arr.length) <- (spaceCnt + arr.length = const)
		System.out.println("Брой тиражи: " + data.size());
		for (Map.Entry<String, String> entry : data.entrySet()) {
			int spaceCnt = cntStdSpace - entry.getValue().length();
			String stdS = String.format("%.2f", std.get(idx));
			String meanS = String.format("%.2f", mean.get(idx++));

			System.out.println(entry.getKey() + ": " + entry.getValue() + " ".repeat(spaceCnt) +
					"std: " + stdS + " ".repeat(cntMeanSpace - ("std: ".length() + stdS.length())) +
					"mean: " + meanS);
		}
	}

	static List<List<Integer>> extractDigitSeries(Map<String, String> series) {
		List<Integer> tmpSeries;
		List<List<Integer>> digitSeries = new ArrayList<>();

		for (Map.Entry<String, String> line : series.entrySet()) {
			String row = line.getValue();
			tmpSeries = Manipulate.parseToInt(row);
			digitSeries.add(tmpSeries);
		}
		return digitSeries;
	}

	static List<List<Double>> newDataList() {
		List<Element> urls = profitUrl();
		Map<String, String> data = profitableSeries(urls);
		List<List<Integer>> list = extractDigitSeries(data);

		List<List<Double>> tmpD = new ArrayList<>();
		List<Double> tmp;
		for (List<Integer> line : list) {
			tmp = new ArrayList<>();
			for (int el : line) {
				tmp.add((Double.parseDouble(String.valueOf(el))));
			}
			tmpD.add(tmp);
		}
		return tmpD;
	}

	static void plotProfitStd() {
		List<Element> urls = profitUrl();
		Map<String, String> data = profitableSeries(urls);
		List<Double> std = getStdFromProfitSeries(data);
		List<Double> x = new ArrayList<>();
		for (int i = 0; i < std.size(); i++) {
			x.add(i + 31.0);
		}
		plot(x, std);
	}

	//todo: ✅ 14.07.25 - За всеки един масив извикай plot

	// Фиксира размера на profit графиката:
	static void plot(List<Double> x, List<Double> y) {
		SwingUtilities.invokeLater(() -> {
			ProfitPlot graph = new ProfitPlot(x, y);
			graph.setSize(700, 400);
			graph.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			graph.setVisible(true);
		});
	}

	static List<String> profitInformation() {
		// Историята на всички тиражи е зад Radware, затова връщаме поне
		// печалбите за последния тираж от емисията, без блокиране и без шум.
		String feed = lastOfficialFromFeed();
		return (feed == null) ? List.of() : List.of(feed);
	}

	protected static String getLastOfficialProfitInfo() {
		// Печалбите за последния тираж идват от работещата GitHub емисия.
		// При провал връщаме точния сигнал, който Main очаква, за да прескочи чисто.
		String feed = lastOfficialFromFeed();
		return (feed == null) ? "CAPTCHA or WiFi ERROR.\n" : feed;
	}

	/**
	 * Чете последния тираж на 6 от 49 от публична GitHub емисия с JSON,
	 * която сама събира резултатите и се обновява редовно.
	 * Не е зад защита от ботове, затова Jsoup я тегли безпрепятствено —
	 * това е обикновено сваляне на текстов файл, не разчита на JavaScript.
	 */
	static String lastOfficialFromFeed() {
		final String feed = "https://raw.githubusercontent.com/gspetrov96-oss/toto-results/main/data/toto_6x49.json";
		try {
			// ignoreContentType, защото файлът е чист JSON, а не HTML.
			String json = Jsoup.connect(feed)
					.ignoreContentType(true)
					.timeout(15_000)
					.execute()
					.body();

			String title = firstMatch(json, "\"title\"\\s*:\\s*\"([^\"]*)\"");
			String jackpot = firstMatch(json, "\"jackpot\"\\s*:\\s*\"([^\"]*)\"");
			String numbersBlock = firstMatch(json, "\"numbers\"\\s*:\\s*\\[([^\\]]*)]");

			List<Integer> nums = new ArrayList<>();
			StringBuilder drawText = new StringBuilder();
			if (numbersBlock != null) {
				Matcher m = Pattern.compile("\\d+").matcher(numbersBlock);
				while (m.find()) {
					int v = Integer.parseInt(m.group());
					nums.add(v);
					if (drawText.length() > 0) {
						drawText.append(" ");
					}
					drawText.append(v);
				}
			}
			if (nums.isEmpty()) {
				return null;
			}

			String stdStr = String.format("%.2f", Std.stdOfRowD(nums));
			String meanStr = String.format("%.2f", Std.mean(nums));

			StringBuilder out = new StringBuilder();
			out.append(title == null ? "6 от 49" : title).append(" - ").append(drawText).append("\n");
			out.append("std: ").append(stdStr).append(" mean: ").append(meanStr).append("\n");
			if (jackpot != null) {
				out.append("Джакпот: ").append(jackpot).append("\n");
			}

			// Печалбите — всеки обект от масива "winnings".
			Matcher w = Pattern.compile(
					"\\{[^}]*?\"label\"\\s*:\\s*\"([^\"]*)\"[^}]*?\"count\"\\s*:\\s*\"([^\"]*)\"[^}]*?\"amount\"\\s*:\\s*\"([^\"]*)\"[^}]*?\"total\"\\s*:\\s*\"([^\"]*)\"[^}]*?}"
			).matcher(json);
			while (w.find()) {
				out.append(w.group(1)).append(" — брой: ").append(w.group(2))
						.append(", по: ").append(w.group(3))
						.append(", общо: ").append(w.group(4)).append("\n");
			}
			return out.toString();

		} catch (IOException e) {
			return null;
		} catch (RuntimeException e) {
			return null;
		}
	}

	private static String firstMatch(String text, String regex) {
		Matcher m = Pattern.compile(regex).matcher(text);
		return m.find() ? m.group(1) : null;
	}
}