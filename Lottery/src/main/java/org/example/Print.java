package org.example;

import java.io.File;
import java.io.FileNotFoundException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Клас {@code Print} служи за изкарване на информация относно тото тегления
 * в структурирана и четима форма в конзолата. Той обработва и показва
 * данни за последни тиражи, изчислява статистики (като стандартно отклонение)
 * и визуализира липсващи числа.
 *
 * <p><b>Какво прави?</b></p>
 * <ul>
 *   <li>Извежда съобщения за нови или последни тото тиражи;</li>
 *   <li>Извлича и показва елементи като: номер на тираж, дати, числа,
 *       стандартно отклонение и средни стойности;</li>
 *   <li>Показва липсващи числа от 6/49 в BgToto и Toto49;</li>
 *   <li>Печатa комбинации и статистически обекти (Map, List).</li>
 * </ul>
 *
 * <p><b>Как го прави?</b></p>
 * <ul>
 *   <li>Чете draw информация от локални файлове чрез {@code ParseURL.readFromFile};</li>
 *   <li>Парсва draw линиите чрез {@code Manipulate.extractElementsFromDrawsLine};</li>
 *   <li>Използва {@code Statistic} за да изчисли стандартно отклонение и средна стойност;</li>
 *   <li>Форматира дата и час с {@code DateTimeFormatter};</li>
 *   <li>Визуализира резултатите с {@code System.out.printf()} във форматирана структура.</li>
 * </ul>
 *
 * <p><b>Защо го прави?</b></p>
 * Този клас изпълнява ролята на **изходен интерфейс** за крайния потребител или за логовете,
 * като гарантира, че данните от тото тегленията се показват ясно, четливо и с нужната статистика.
 * Също така предупреждава за липсващи числа – информация от съществено значение за анализи.
 *
 * <p><b>Основни методи:</b></p>
 * <ul>
 *   <li>{@code messageX(boolean isNew, boolean[] checkRes)} – показва съобщение за текущото теглене, включително std и avg;</li>
 *   <li>{@code messageOld(boolean isNew)} – показва информация за последното познато теглене от BgToto;</li>
 *   <li>{@code print7x7OfficialDraw(List<String> data, boolean isSuppose)} – отпечатва draw в 7x7 матричен формат;</li>
 *   <li>{@code printList(List<Integer> list)} – отпечатва List от цели числа хоризонтално;</li>
 *   <li>{@code printListOfMap(Map<Integer, Integer> map)} – отпечатва ключ-стойност структури от draw map;</li>
 *   <li>{@code printMap(Map<Integer, List<Integer>> map)} – отпечатва вложени map структури от draw данни.</li>
 * </ul>
 *
 * <p><b>Зависимости:</b></p>
 * Използва помощни класове:
 * <ul>
 *   <li>{@code Statistic} – изчислява отклонения и средни стойности;</li>
 *   <li>{@code Manipulate} – парсва draw линии от файлове;</li>
 *   <li>{@code ParseURL} – извлича последни draw редове от файлове;</li>
 *   <li>{@code Checks} – открива липсващи числа от последни тегления;</li>
 *   <li>{@code java.time} – работи с дата и час.</li>
 * </ul>
 *
 * @author bNN
 * @version 1.0
 */
public class Print {
    public static void main(String[] args) throws FileNotFoundException {
        boolean[] b = {false,false,false};
        messageX(true,b,Manipulate.getThreeOfficialDB());
    }

    private static void missingMsg(List<Integer> data, String name) {
        if (data.isEmpty()) {
            System.out.print(name + ": Няма липсващи тиражи към момента.   ");
        } else if (data.size() == 1) {
            System.out.println(name + ": Липсва тираж с номер: " + data);
        } else {
            System.out.println(name + ": Липсват тиражи с номера: " + data);
        }
    }

    /**
     * Принтира резултата от тиража във вид на 7х7 матрица
     * <p>-  -  -  -  -  -  - </p>
     * <p>-  -  -  -  - 13  - </p>
     * <p>-  -  -  -  -  -  - </p>
     * <p>22 23  -  -  - 27  -</p>
     * <p>-  -  -  -  -  -  - </p>
     * <p>- 37  -  -  -  -  - </p>
     * <p> -  -  - 46  -  -  -</p>
     *
     * @param data List<"String"> Резултат от тиража във вид:   1 2 3 4 5 6
     */
    static void printThis7x7Draw(List<String> data, boolean isThereAnyNewProposal) {
        int[][] matrix = Manipulate.fill649Arr();
        int[][] tmp = new int[7][7];
        String[] res = new String[data.size()];

        if (!isThereAnyNewProposal) {
            res = data.getLast().split(" ");
        } else {
            for (int i = 0; i < data.size(); i++) {
                res[i] = data.get(i);
            }
        }

        int digit;
        for (String el : res) {
            try {
                digit = Integer.parseInt(el);
                //todo: ⛔ 22.03.25 - Не явно инициализира елементи на tmp[][]...
                Manipulate.searchThisElIn649Matrix(digit, matrix, tmp);
            } catch (NumberFormatException e) {
                System.out.println("404: printThis7x7Draw(): Не мога да извлека числото на тиража.");
                return;
            }
        }

        for (int i = 0; i < tmp.length; i++) {
            for (int j = 0; j < tmp[i].length; j++) {
                if (tmp[i][j] != 0) {
                    System.out.print((tmp[i][j] + " "));
                } else System.out.print(" - ");
            }
            System.out.println();
        }
        System.out.println();
    }

    static void printMap(Map<Integer, List<Integer>> map) {
        String one;
        final int SPACES = 3;
        for (Map.Entry<Integer, List<Integer>> x : map.entrySet()) {
            if (x.getValue().isEmpty()) continue;
            one = (x.getKey() == 1) ? " срещане за:  " : " срещания за: ";
            System.out.println(x.getKey()
                    + one + " ".repeat(SPACES - (x.getKey()).toString().length())
                    + x.getValue());
        }
    }

    protected static void printList(List<Integer> list) {
        for (int el : list) System.out.print(el + " ");
    }

    protected static void printMatchingInfo(Map<Integer, Integer> digitIdx) {
        for (Map.Entry<Integer, Integer> x : digitIdx.entrySet()) {
            if (!digitIdx.isEmpty()) {
                System.out.print(x.getKey() + " на индекс: " + x.getValue() + "\n");
            } else System.out.println(" Няма съвпадения ;(");
        }
        System.out.println();
    }

    static void lastOfficialDraw() {
        Print.printThis7x7Draw(
                ParseURL.readDB("/Users/blagojnikolov/Desktop/@tmp/bgToto.txt"), false);
    }

    /**
	 * Извежда съобщения в конзолата относно текущия тираж на играта 6 от 49,
	 * в зависимост от това дали има нови данни и кои източници са били използвани.
	 *
	 * <p>Методът:
	 * <ul>
	 *   <li>Избира подходящ файл и URL източник, на база състоянието на {@code checkRes}.</li>
	 *   <li>Извлича последния запис от съответния файл.</li>
	 *   <li>Ако {@code isNew} е истина:
	 *     <ul>
	 *       <li>Форматира и отпечатва информация за новия тираж: номер, числа, дата и източник.</li>
	 *     </ul>
	 *   </li>
	 *   <li>Ако {@code isNew} е лъжа:
	 *     <ul>
	 *       <li>Извежда съобщение, че няма нов тираж за деня.</li>
	 *       <li>Форматира и отпечатва датата, часа и деня от седмицата.</li>
	 *       <li>Отпечатва последния наличен тираж от архива.</li>
	 *     </ul>
	 *   </li>
	 *   <li>Накрая извиква методи за откриване на липсващи тиражи:
	 *     <ul>
	 *       <li>{@code Checks.bgTotoMissing()}</li>
	 *       <li>{@code Checks.toto49Missing()}</li>
	 *     </ul>
	 *   </li>
	 * </ul>
	 *
	 * @param isNew    дали има нов тираж (true – нов, false – няма)
	 * @param checkRes булев масив с резултати от проверки:
	 *                                  <ul>
	 *                                    <li>{@code checkRes[0]} – успех на проверката за bgToto</li>
	 *                                    <li>{@code checkRes[1]} – успех за toto49</li>
	 *                                    <li>{@code checkRes[2]} – успех за officialToto (toto.bg)</li>
	 *                                  </ul>
	 *
	 *                 <p>Примерна конзолна информация:
	 *                 <pre>
	 *                 Няма нови тиражи от <a href="https://bgtoto.com/6ot49_arhiv.php">...</a>; https://www.toto49.com/arhiv/toto_49/2025; https://info.toto.bg;
	 *                 към 09 Apr 2025 - 0:36:3 - СРЯДА.
	 *                 <p>Последения архив с номер на тираж 28 e: 2, 4, 10, 39, 44, 47 от 06 Apr 2025. - НЕДЕЛЯ </p>
	 *                 <p>BgToto: Няма липсващи тиражи към момента.   Toto49: Липсва тираж с номер: [25]</p>
	 *                 </pre>
	 */
    static void messageX(boolean isNew, boolean[] checkRes, List<String> siteData) throws FileNotFoundException {
        // Логиката е първо проверява за нов тираж, записва го в съответните файлове и след това messageX чете от
        // тези файлове информацията.
        // fromSite.txt - Пази данните само от toto49.com и toto.bg, а bgTotoFromSite.txt от bgtoto.com
        String Url0 = "https://toto.bg";
        String Url1 = "https://bgtoto.com/";
        String Url2 = "https://toto49.com/";

        String fromFile = "", URL = "";
        String fromFile0 = "/Users/blagojnikolov/Desktop/@tmp/bgTotoFromSite.txt";
        String fromFile1 = "/Users/blagojnikolov/Desktop/@tmp/fromSite.txt";

        // Главният архив винаги съдържа най-новия тираж (виж Write.writeThisDrawInAllFiles()).
        fromFile = fromFile0;
        URL = Url0;
        // Източникът е този ред от siteData, който е най-новият. Ред: 0 = toto.bg, 1 = bgtoto.com, 2 = toto49.com
        String[] urlsByIdx = {Url0, Url1, Url2};
        String newest = Checks.getNewDrawFromSite(siteData);
        if (newest != null) {
            // toto.bg (0) се проверява последен, защото при неуспех там стои копие от архива, а не данни от сайта.
            for (int i : new int[]{1, 2, 0}) {
                if (i < siteData.size() && siteData.get(i).trim().equals(newest.trim())) {
                    URL = urlsByIdx[i];
                    break;
                }
            }
        }

        String data = ParseURL.readFromFile(new File(fromFile)).getLast();
        String[] elements = Manipulate.extractElementsFromDrawsLine(data);

        String drawIdx = elements[0];
        String date = elements[1];
        String numbers = elements[2];


        double numbersStd = Statistic.calculateStd(numbers);
        double mean = Statistic.lastDrawAvrValue();

        if (isNew) {
            System.out.printf("✓ Нов тираж: - номер %s: %s - std: %.2f, avr: %.2f - от %s - %s.\n\n"
                    , drawIdx, numbers, numbersStd, mean, date, URL);
        } else {
            DateTimeFormatter formatter = DateTimeFormatter
                    .ofPattern("dd MMM yyyy", Locale.ENGLISH);

            LocalDate now = LocalDate.now();
            String timeNow = Date.timeNow();
            String dateNow = now.format(formatter);

            String dayOfWeek = now.getDayOfWeek()
                    .getDisplayName(TextStyle.FULL, Locale.forLanguageTag("bg")).toUpperCase();
            System.out.printf("✘ Няма нови тиражи от %s; %s; %s; към %s - %s - %s.%n",
                    Url0, Url1, Url2, dateNow, timeNow, dayOfWeek);
            Date.timeDuration();
            System.out.printf("Последения архив с номер на тираж %s e: %s - std: %.2f, avr: %.2f от %s - %s.%n%n",
                    elements[0], elements[2], numbersStd, mean, elements[1], elements[3]);

            List<Integer> bgTotoMissing = Checks.bgTotoMissing(siteData);
            missingMsg(bgTotoMissing, "BgToto");

            List<Integer> toto49Missing = Checks.toto49Missing(siteData);
            missingMsg(toto49Missing, "Toto49");
            System.out.println();
        }
    }

    protected static long profitInfo() {
        long time = -1;
        long start = System.nanoTime();
        System.out.print("\nИнфо за печелившите числа искаш ли: ");

        String answer = Manipulate.answerRgx("Y", "N");
        if (answer.equals("Y")) {
            List<String> lists = Profitable.profitInformation();
            for (String line : lists) System.out.print(line);
            long end = System.nanoTime();
            time = Math.round((float) (end - start));
        }
        return time;
    }

    protected static void lastDrawProfitInfo(String lastOfficialDraw) {
        System.out.println();
        System.out.print(lastOfficialDraw);
    }

    static void duration(double durations, String text) {
        if (durations < 60) {
            System.out.printf
                    ("%s: %.1f s%n", text, durations);
        } else {
            int totalSeconds = (int) Math.round(durations);
            int minutes = totalSeconds / 60;
            int seconds = totalSeconds % 60;
            System.out.printf("%s: %d мин %02d сек%n", text, minutes, seconds);
        }
    }

    /**
     * Извежда съобщение в конзолата относно състоянието на последното теглене от Българския тото.
     *
     * <p>Методът работи в два режима, в зависимост от стойността на параметъра {@code isNew}:
     *
     * <ul>
     *   <li><strong>Ако {@code isNew} е {@code true}</strong>:
     *     <ul>
     *       <li>Чете последния ред от файл <code>bgTotoFromSite.txt</code>.</li>
     *       <li>Разделя информацията (дати, номера, тиражи) чрез RegEx разделител <code>" {3}"</code> (тройно интервално разделяне).</li>
     *       <li>Извежда съобщение от вида:
     *         <pre>
     * Нов тираж: &lt;тираж&gt; - номер: &lt;числа&gt; - от &lt;дата&gt;.
     *         </pre>
     *       </li>
     *     </ul>
     *   </li>
     *
     *   <li><strong>Ако {@code isNew} е {@code false}</strong>:
     *     <ul>
     *       <li>Извежда съобщение, че няма нови тиражи.</li>
     *       <li>Включва текущата дата и ден от седмицата.</li>
     *       <li>Примерен изход:
     *         <pre>
     * Няма нови тиражи от https://bgtoto.com/6ot49_arhiv.php към 30 Mar 2025 - SUNDAY.
     *         </pre>
     *       </li>
     *     </ul>
     *   </li>
     * </ul>
     *
     * <p><strong>Забележка:</strong> Пътят към файла е хардкоднат и специфичен за системата на потребителя.
     * Може да се направи по-гъвкав чрез {@code System.getProperty("user.home")}.
     *
     * @param isNew булев флаг, указващ дали има ново теглене ({@code true}) или не ({@code false})
     */
//	static void messageOld(boolean isNew) {
//		String fromFile = "/Users/blagojnikolov/Desktop/@tmp/bgTotoFromSite.txt";
//		String data = ParseURL.readFromFile(new File(fromFile)).getLast();
//		String[] elements = Manipulate.extractElementsFromDrawsLine(data);
//		if (isNew) {
//			String date = elements[0];
//			String draws = elements[1];
//			String numbers = elements[2];
//			System.out.printf("Нов тираж: %s - номер: %s - от %s.\n", draws, numbers, date);
//		} else {
//			String Url = "https://bgtoto.com/6ot49_arhiv.php";
//			LocalDate now = LocalDate.now();
//			DateTimeFormatter formatter = DateTimeFormatter
//					.ofPattern("dd MMM yyyy", Locale.ENGLISH);
//
//			String nowTime = Date.timeNow();
//			String nowDate = now.format(formatter);
//			String date = now.getDayOfWeek()
//					.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("bg")).toUpperCase();
//			System.out.printf("Няма нови тиражи от %s към %s - %s - %s. ",
//					Url, nowDate, nowTime, date);
//			Date.timeDuration();
//			System.out.printf("Последения архив с номер на тираж %s e: %s от %s. - %s%n%n",
//					elements[0], elements[2], elements[1], elements[3]);
//
//			List<Integer> bgTotoMissing = Checks.bgTotoMissing();
//			missingMsg(bgTotoMissing, "BgToto");
//
//			List<Integer> toto49Missing = Checks.toto49Missing();
//			missingMsg(toto49Missing, "Toto49");
//		}
//	}
}
