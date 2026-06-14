import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;
import javax.microedition.io.*;
import javax.microedition.rms.*;
import java.io.*;
import java.util.Vector;

public class RetroReddit extends MIDlet implements CommandListener {
    private Display display;
    public RedditCanvas canvas;
    public NativeRedditForm nativeForm;
    
    private Form searchForm, searchUserForm, settingsForm, aboutForm, openUrlForm;
    private List menuList, subredditsList;
    private TextField searchField, searchUserField, urlField;
    private TextBox copyUrlBox;
    private ChoiceGroup themeChoice, fontChoice, imgScaleChoice, canvasChoice, imgToggleChoice;
    private Command cmdBack, cmdExit;

    public static int themeColor = 0; 
    public static int fontSize = Font.SIZE_SMALL;
    public static int imageScale = 100;
    public static boolean useCanvas = true;
    public static boolean showImages = true;
    private static final String RMS_NAME = "RetroRedditPrefs";

    public void startApp() {
        if (display == null) {
            display = Display.getDisplay(this);
            loadSettings();
            
            cmdBack = new Command("Back", Command.BACK, 1);
            cmdExit = new Command("Exit", Command.EXIT, 1);
            initForms();
            
            canvas = new RedditCanvas(this);
            nativeForm = new NativeRedditForm(this);
            
            openPage("http://www.retroreddit.com/r/popular", "POPULAR", RedditCanvas.STATE_FEED, 0);
        }
    }

    private void initForms() {
        menuList = new List("RetroReddit Menu", List.IMPLICIT);
        menuList.append("Subreddits", null);
        menuList.append("Search Subreddit", null);
        menuList.append("Search User", null);
        menuList.append("Open Reddit Link", null);
        menuList.append("Settings", null);
        menuList.append("Clear Memory/Cache", null);
        menuList.append("About & Info", null);
        menuList.append("Exit", null);
        menuList.addCommand(cmdBack);
        menuList.setCommandListener(this);

        subredditsList = new List("Subreddits", List.IMPLICIT);
        String[] subs = {"all", "askreddit", "movies", "gaming", "worldnews", "news", "todayilearned", "programming", "vintagecomputing", "retrobattlestations"};
        for(int i = 0; i < subs.length; i++) {
            subredditsList.append("r/" + subs[i], null);
        }
        subredditsList.addCommand(cmdBack);
        subredditsList.setCommandListener(this);

        searchForm = new Form("Search Subreddit");
        searchField = new TextField("Search group by word:", "", 30, TextField.ANY);
        searchForm.append(searchField);
        searchForm.addCommand(new Command("Search", Command.OK, 1));
        searchForm.addCommand(cmdBack);
        searchForm.setCommandListener(this);

        searchUserForm = new Form("Search User");
        searchUserField = new TextField("Enter username:", "", 30, TextField.ANY);
        searchUserForm.append(searchUserField);
        searchUserForm.addCommand(new Command("Search", Command.OK, 1));
        searchUserForm.addCommand(cmdBack);
        searchUserForm.setCommandListener(this);
        
        openUrlForm = new Form("Open Reddit Link");
        urlField = new TextField("Paste URL:", "", 200, TextField.URL);
        openUrlForm.append(urlField);
        openUrlForm.addCommand(new Command("Open", Command.OK, 1));
        openUrlForm.addCommand(cmdBack);
        openUrlForm.setCommandListener(this);

        copyUrlBox = new TextBox("Copy URL", "", 250, TextField.ANY);
        copyUrlBox.addCommand(cmdBack);
        copyUrlBox.setCommandListener(this);

        settingsForm = new Form("Settings");
        canvasChoice = new ChoiceGroup("Canvas Mode", Choice.EXCLUSIVE);
        canvasChoice.append("Active Canvas", null); canvasChoice.append("Off Canvas", null);
        canvasChoice.setSelectedIndex(useCanvas ? 0 : 1, true);
        
        fontChoice = new ChoiceGroup("Font Size", Choice.EXCLUSIVE);
        fontChoice.append("Small", null); fontChoice.append("Medium", null); fontChoice.append("Large", null);
        fontChoice.setSelectedIndex(fontSize == Font.SIZE_SMALL ? 0 : (fontSize == Font.SIZE_MEDIUM ? 1 : 2), true);
        
        themeChoice = new ChoiceGroup("Theme Color", Choice.EXCLUSIVE);
        themeChoice.append("White", null); themeChoice.append("Black", null); themeChoice.append("Blue", null);
        themeChoice.setSelectedIndex(themeColor, true);
        
        imgScaleChoice = new ChoiceGroup("Image Optimization", Choice.EXCLUSIVE);
        imgScaleChoice.append("100x100 scale", null); imgScaleChoice.append("50x50 scale", null);
        imgScaleChoice.setSelectedIndex(imageScale == 100 ? 0 : 1, true);
        
        imgToggleChoice = new ChoiceGroup("Load Images", Choice.EXCLUSIVE);
        imgToggleChoice.append("Yes", null); imgToggleChoice.append("No", null);
        imgToggleChoice.setSelectedIndex(showImages ? 0 : 1, true);
        
        settingsForm.append(canvasChoice); settingsForm.append(fontChoice); 
        settingsForm.append(themeChoice); settingsForm.append(imgScaleChoice);
        settingsForm.append(imgToggleChoice);
        
        settingsForm.addCommand(new Command("Save", Command.OK, 1));
        settingsForm.addCommand(cmdBack);
        settingsForm.setCommandListener(this);

        aboutForm = new Form("About");
        aboutForm.append(new StringItem("RetroReddit", "Unofficial adaptation for vintage computers.\nIdeas by Jazmin Rocio, created by Gemini AI"));
        aboutForm.addCommand(cmdBack);
        aboutForm.setCommandListener(this);
    }

    private void loadSettings() {
        try {
            RecordStore rs = RecordStore.openRecordStore(RMS_NAME, true);
            if (rs.getNumRecords() > 0) {
                byte[] data = rs.getRecord(1);
                DataInputStream dis = new DataInputStream(new ByteArrayInputStream(data));
                useCanvas = dis.readBoolean();
                fontSize = dis.readInt();
                themeColor = dis.readInt();
                imageScale = dis.readInt();
                showImages = dis.readBoolean();
                dis.close();
            }
            rs.closeRecordStore();
        } catch (Exception e) {}
    }

    private void saveSettings() {
        try {
            RecordStore rs = RecordStore.openRecordStore(RMS_NAME, true);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream dos = new DataOutputStream(baos);
            dos.writeBoolean(useCanvas);
            dos.writeInt(fontSize);
            dos.writeInt(themeColor);
            dos.writeInt(imageScale);
            dos.writeBoolean(showImages);
            byte[] data = baos.toByteArray();
            if (rs.getNumRecords() == 0) rs.addRecord(data, 0, data.length);
            else rs.setRecord(1, data, 0, data.length);
            dos.close();
            rs.closeRecordStore();
        } catch (Exception e) {}
    }

    public void showMenu() { display.setCurrent(menuList); }
    
    public void showCopyUrlBox(String url) {
        copyUrlBox.setString(url);
        display.setCurrent(copyUrlBox);
    }
    
    public void openPage(String url, String title, int state, int page) {
        if (useCanvas) {
            canvas.loadPage(url, title, state, page);
            display.setCurrent(canvas);
        } else {
            nativeForm.loadPage(url, title, state, page);
            display.setCurrent(nativeForm);
        }
    }

    public void processGlobalClickUrl(String url) {
        if (url == null || url.length() == 0) return;
        if (url.startsWith("LOCAL_PAGE:")) return; 
        
        if (url.indexOf("/user/") != -1 || url.indexOf("/s/") != -1) openPage(url, "USER", RedditCanvas.STATE_USER, 0);
        else if (url.indexOf("/comments/") != -1 || (url.indexOf("/r/") != -1 && url.length() > 30)) openPage(url, "THREAD", RedditCanvas.STATE_THREAD, 0);
        else if (url.indexOf("/r/") != -1) openPage(url, RedditCanvas.extractAttribute(url, "/r/", "/").toUpperCase(), RedditCanvas.STATE_FEED, 0);
        else openPage(url, "BROWSING", RedditCanvas.STATE_FEED, 0);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdExit) { notifyDestroyed(); } 
        else if (c == cmdBack) { 
            if (d == subredditsList || d == searchForm || d == searchUserForm || d == openUrlForm || d == settingsForm || d == aboutForm) display.setCurrent(menuList);
            else if (d == copyUrlBox) display.setCurrent(useCanvas ? (Displayable)canvas : (Displayable)nativeForm);
            else {
                if(useCanvas) display.setCurrent(canvas);
                else display.setCurrent(nativeForm);
            }
        } 
        else if (d == menuList && c == List.SELECT_COMMAND) {
            int idx = menuList.getSelectedIndex();
            if (idx == 0) display.setCurrent(subredditsList);
            else if (idx == 1) display.setCurrent(searchForm);
            else if (idx == 2) display.setCurrent(searchUserForm);
            else if (idx == 3) display.setCurrent(openUrlForm);
            else if (idx == 4) display.setCurrent(settingsForm);
            else if (idx == 5) {
                System.gc(); 
                Alert alert = new Alert("Cache", "Application cache & memory cleared.", null, AlertType.INFO);
                alert.setTimeout(1500);
                display.setCurrent(alert, menuList);
            }
            else if (idx == 6) display.setCurrent(aboutForm);
            else if (idx == 7) notifyDestroyed(); 
        }
        else if (d == subredditsList && c == List.SELECT_COMMAND) {
            String sub = subredditsList.getString(subredditsList.getSelectedIndex()).substring(2);
            openPage("http://www.retroreddit.com/r/" + sub, "R/" + sub.toUpperCase(), RedditCanvas.STATE_FEED, 0);
        }
        else if (d == searchForm && c.getCommandType() == Command.OK) {
            String target = searchField.getString().trim().toLowerCase();
            if (target.length() > 0) openPage("http://www.retroreddit.com/r/" + target, "R/" + target.toUpperCase(), RedditCanvas.STATE_FEED, 0);
        }
        else if (d == searchUserForm && c.getCommandType() == Command.OK) {
            String target = searchUserField.getString().trim();
            if (target.length() > 0) openPage("http://www.retroreddit.com/user/" + target, "USER/" + target.toUpperCase(), RedditCanvas.STATE_USER, 0);
        }
        else if (d == openUrlForm && c.getCommandType() == Command.OK) {
            String targetUrl = urlField.getString().trim();
            targetUrl = RedditCanvas.replaceString(targetUrl, "www.reddit.com", "www.retroreddit.com");
            targetUrl = RedditCanvas.replaceString(targetUrl, "old.reddit.com", "www.retroreddit.com");
            if (targetUrl.length() > 0) openPage(targetUrl, "LINK", RedditCanvas.STATE_THREAD, 0);
        }
        else if (d == settingsForm && c.getCommandType() == Command.OK) {
            useCanvas = (canvasChoice.getSelectedIndex() == 0);
            int fIdx = fontChoice.getSelectedIndex();
            fontSize = (fIdx == 0) ? Font.SIZE_SMALL : ((fIdx == 1) ? Font.SIZE_MEDIUM : Font.SIZE_LARGE);
            themeColor = themeChoice.getSelectedIndex();
            imageScale = (imgScaleChoice.getSelectedIndex() == 0) ? 100 : 50;
            showImages = (imgToggleChoice.getSelectedIndex() == 0);
            
            saveSettings();
            canvas.refreshConfiguration();
            
            if(useCanvas) display.setCurrent(canvas);
            else display.setCurrent(nativeForm);
        }
    }
    public void pauseApp() {}
    public void destroyApp(boolean u) {}
}

// --- NATIVE FORM FALLBACK (OFF CANVAS MODE) ---
class NativeRedditForm extends Form implements Runnable, CommandListener {
    public RetroReddit midlet;
    public String currentUrl = "";
    private String headerTitle = "";
    private int currentState;
    private int currentPage = 0;
    private int parsedItemCount = 0;
    private final int ITEMS_PER_PAGE = 10;
    
    private Command cmdMenu, cmdBack, cmdRefresh, cmdCopy;
    
    public NativeRedditForm(RetroReddit midlet) {
        super("RetroReddit");
        this.midlet = midlet;
        cmdMenu = new Command("Menu", Command.ITEM, 2);
        cmdBack = new Command("Back", Command.BACK, 3);
        cmdRefresh = new Command("Refresh", Command.ITEM, 4);
        cmdCopy = new Command("Copy URL", Command.ITEM, 5);
        
        addCommand(cmdMenu); addCommand(cmdBack); 
        addCommand(cmdRefresh); addCommand(cmdCopy);
        setCommandListener(this);
    }

    public void loadPage(String url, String title, int state, int page) {
        this.currentUrl = RedditCanvas.cleanUrl(url);
        this.headerTitle = title;
        this.currentState = state;
        this.currentPage = page;
        this.parsedItemCount = 0;
        deleteAll();
        setTitle(title);
        append(new StringItem(null, "Loading page " + (page + 1) + "..."));
        new Thread(this).start();
    }

    public void run() {
        HttpConnection hc = null;
        InputStream is = null;
        try {
            hc = (HttpConnection) Connector.open(currentUrl);
            hc.setRequestMethod(HttpConnection.GET);
            if (hc.getResponseCode() == HttpConnection.HTTP_OK) {
                is = hc.openInputStream();
                
                Vector parsedElements = new Vector();
                StringBuffer sb = new StringBuffer();
                int ch; int loopCounter = 0; int imgCount = 0;
                
                while ((ch = is.read()) != -1) {
                    sb.append((char) ch);
                    if (ch == '\n') {
                        String line = sb.toString();
                        sb.setLength(0);
                        loopCounter++;
                        if (loopCounter % 15 == 0) { try { Thread.sleep(2); } catch (Exception ex) {} }
                        
                        String trimmed = line.trim();
                        String upperLine = trimmed.toUpperCase();
                        
                        if (upperLine.indexOf("<FORM") != -1 || upperLine.indexOf("<TEXTAREA") != -1 || upperLine.indexOf("<NAV") != -1) continue;
                        
                        if (RetroReddit.showImages && trimmed.indexOf("<img") != -1 && trimmed.indexOf("src=\"") != -1) {
                            String imgSrc = RedditCanvas.extractAttribute(trimmed, "src=\"", "\"");
                            if (imgSrc.length() > 0) {
                                imgCount++;
                                parsedItemCount++;
                                if (parsedItemCount > currentPage * ITEMS_PER_PAGE && parsedItemCount <= (currentPage + 1) * ITEMS_PER_PAGE) {
                                    if (!imgSrc.startsWith("http")) {
                                        if (imgSrc.startsWith("/")) imgSrc = "http://www.retroreddit.com" + imgSrc;
                                        else imgSrc = "http://www.retroreddit.com/" + imgSrc;
                                    }
                                    String proxyUrl = imgSrc;
                                    if (imgSrc.indexOf("image.php") == -1) {
                                        proxyUrl = "http://www.retroreddit.com/image.php?url=" + imgSrc + "&size=" + RetroReddit.imageScale;
                                    }
                                    Image scaledImg = RedditCanvas.downloadAndScaleImage(proxyUrl, RetroReddit.imageScale);
                                    if (scaledImg != null) parsedElements.addElement(new ImageRecord(scaledImg));
                                }
                            }
                        }

                        if (trimmed.length() > 0 && trimmed.indexOf("<script") == -1 && trimmed.indexOf("<style") == -1) {
                            if (upperLine.indexOf("ASKREDDIT") != -1 && upperLine.indexOf("MOVIES") != -1 && upperLine.indexOf("GAMING") != -1) continue;

                            if (currentState == RedditCanvas.STATE_FEED) {
                                if (trimmed.indexOf("<a href=") != -1 && trimmed.indexOf("</a>") != -1) {
                                    String href = RedditCanvas.extractAttribute(trimmed, "href=\"", "\"");
                                    String text = RedditCanvas.stripHTML(trimmed);
                                    if (text.length() > 2 && href.length() > 1 && !href.equals("/") && !RedditCanvas.isIgnoredMenuText(text, href)) {
                                        parsedItemCount++;
                                        if (parsedItemCount > currentPage * ITEMS_PER_PAGE && parsedItemCount <= (currentPage + 1) * ITEMS_PER_PAGE) {
                                            parsedElements.addElement(new FeedLink(text, "", href));
                                        }
                                    }
                                } else {
                                    String cleanMeta = RedditCanvas.stripHTML(trimmed);
                                    String lower = cleanMeta.toLowerCase();
                                    if (cleanMeta.length() > 0 && cleanMeta.length() < 80 && !RedditCanvas.isIgnoredMenuText(cleanMeta, "")) {
                                        if (lower.indexOf("point") != -1 || lower.indexOf("vote") != -1 || lower.indexOf("comment") != -1 || lower.indexOf("by ") != -1 || lower.indexOf("ago") != -1) {
                                            if (parsedItemCount > currentPage * ITEMS_PER_PAGE && parsedItemCount <= (currentPage + 1) * ITEMS_PER_PAGE) {
                                                if (parsedElements.size() > 0 && parsedElements.lastElement() instanceof FeedLink) {
                                                    FeedLink lastItem = (FeedLink) parsedElements.lastElement();
                                                    if (lastItem.meta.equals("")) lastItem.meta = cleanMeta;
                                                    else if (lastItem.meta.length() < 100) lastItem.meta += " | " + cleanMeta;
                                                }
                                            }
                                        }
                                    }
                                }
                            } else if (currentState == RedditCanvas.STATE_THREAD || currentState == RedditCanvas.STATE_USER) {
                                boolean hasLink = (trimmed.indexOf("<a href=") != -1 && trimmed.indexOf("</a>") != -1);
                                if (hasLink) {
                                    String href = RedditCanvas.extractAttribute(trimmed, "href=\"", "\"");
                                    String text = RedditCanvas.stripHTML(trimmed);
                                    if (text.length() > 0 && !RedditCanvas.isIgnoredMenuText(text, href)) {
                                        parsedItemCount++;
                                        if (parsedItemCount > currentPage * ITEMS_PER_PAGE && parsedItemCount <= (currentPage + 1) * ITEMS_PER_PAGE) {
                                            parsedElements.addElement(new FeedLink(text, "[Link/User]", href));
                                            parsedElements.addElement("-----");
                                        }
                                    }
                                } else {
                                    String text = RedditCanvas.stripHTML(trimmed);
                                    if (text.length() > 0 && !RedditCanvas.isIgnoredMenuText(text, "")) {
                                        parsedItemCount++;
                                        if (parsedItemCount > currentPage * ITEMS_PER_PAGE && parsedItemCount <= (currentPage + 1) * ITEMS_PER_PAGE) {
                                            parsedElements.addElement(text);
                                            parsedElements.addElement("-----"); 
                                        }
                                    }
                                }
                            }
                        }
                        
                        if (parsedItemCount > (currentPage + 1) * ITEMS_PER_PAGE) break; 
                    }
                }
                
                if (currentPage > 0) parsedElements.insertElementAt(new FeedLink("<- Previous Page", "", "LOCAL_PAGE:" + (currentPage - 1)), 0);
                if (parsedItemCount > (currentPage + 1) * ITEMS_PER_PAGE) parsedElements.addElement(new FeedLink("Next Page ->", "Load next part of the post", "LOCAL_PAGE:" + (currentPage + 1)));
                
                deleteAll();
                if (parsedElements.isEmpty()) {
                    append(new StringItem(null, "No readable data found."));
                } else {
                    for (int i = 0; i < parsedElements.size(); i++) {
                        Object el = parsedElements.elementAt(i);
                        if (el instanceof FeedLink) {
                            final FeedLink fl = (FeedLink) el;
                            String cleanMeta = (fl.meta == null || fl.meta.trim().length() == 0) ? null : fl.meta;
                            StringItem item = new StringItem(null, fl.title + (cleanMeta != null ? ("\n" + cleanMeta) : ""));
                            item.setLayout(Item.LAYOUT_NEWLINE_AFTER);
                            item.addCommand(new Command("Open", Command.ITEM, 1));
                            item.setItemCommandListener(new ItemCommandListener() {
                                public void commandAction(Command c, Item itm) {
                                    if (fl.url.startsWith("LOCAL_PAGE:")) {
                                        int nextPage = Integer.parseInt(fl.url.substring(11));
                                        midlet.openPage(currentUrl, headerTitle, currentState, nextPage);
                                    } else {
                                        midlet.processGlobalClickUrl(fl.url);
                                    }
                                }
                            });
                            append(item);
                        } else if (el instanceof ImageRecord) {
                            Image img = ((ImageRecord) el).img;
                            append(new ImageItem(null, img, ImageItem.LAYOUT_CENTER | ImageItem.LAYOUT_NEWLINE_BEFORE | ImageItem.LAYOUT_NEWLINE_AFTER, "img"));
                        } else {
                            StringItem tItem = new StringItem(null, el.toString());
                            if (currentState == RedditCanvas.STATE_THREAD || currentState == RedditCanvas.STATE_USER) {
                                if (!el.toString().equals("-----")) {
                                    tItem.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, RetroReddit.fontSize));
                                }
                            }
                            append(tItem);
                        }
                    }
                }
            } else {
                deleteAll();
                append(new StringItem("Error", "HTTP " + hc.getResponseCode()));
            }
        } catch (Exception e) {
            deleteAll();
            append(new StringItem("Error", "Network connection failed."));
        } finally {
            try { if (is != null) is.close(); } catch (Exception e) {}
            try { if (hc != null) hc.close(); } catch (Exception e) {}
        }
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdMenu) midlet.showMenu();
        else if (c == cmdRefresh) loadPage(currentUrl, headerTitle, currentState, currentPage);
        else if (c == cmdCopy) midlet.showCopyUrlBox(currentUrl);
        else if (c == cmdBack) {
            if (currentState != RedditCanvas.STATE_FEED) midlet.openPage("http://www.retroreddit.com/r/popular", "POPULAR", RedditCanvas.STATE_FEED, 0);
        }
    }
}

// --- CUSTOM CANVAS MODE ---
class RedditCanvas extends Canvas implements Runnable {
    private RetroReddit midlet;
    private Font font, fontSmall, fontBold;
    
    public static final int STATE_FEED = 0;
    public static final int STATE_THREAD = 1;
    public static final int STATE_USER = 2;
    private int currentState = STATE_FEED;

    public String currentUrl = "http://www.retroreddit.com/r/popular";
    private String headerTitle = "POPULAR";
    private String statusState = "Loading...";

    private int scrollY = 0, maxScroll = 0;
    private int lastTouchY = 0;
    private boolean isDragMode = false, isKeyboardAction = false;
    private int focusedIndex = 0;
    
    private int currentPage = 0;
    private int parsedItemCount = 0;
    private final int ITEMS_PER_PAGE = 10;
    
    private Vector elements = new Vector(); 
    private Vector hitboxes = new Vector();
    private int colorBg, colorFg, colorLink, colorMeta, colorLine, colorFocus;
    
    private Command cmdOpen, cmdMenu, cmdBack, cmdRefresh, cmdCopy;
    
    public RedditCanvas(RetroReddit midlet) {
        this.midlet = midlet;
        setFullScreenMode(true);
        refreshConfiguration();
        
        cmdOpen = new Command("Open", Command.OK, 1);
        cmdMenu = new Command("Menu", Command.ITEM, 2);
        cmdBack = new Command("Back", Command.BACK, 3);
        cmdRefresh = new Command("Refresh", Command.ITEM, 4);
        cmdCopy = new Command("Copy URL", Command.ITEM, 5);
        
        addCommand(cmdOpen);
        addCommand(cmdMenu);
        addCommand(cmdBack);
        addCommand(cmdRefresh);
        addCommand(cmdCopy);
        
        setCommandListener(new CommandListener() {
            public void commandAction(Command c, Displayable d) {
                if (c == cmdMenu) RedditCanvas.this.midlet.showMenu();
                else if (c == cmdRefresh) loadPage(currentUrl, headerTitle, currentState, currentPage);
                else if (c == cmdCopy) RedditCanvas.this.midlet.showCopyUrlBox(currentUrl);
                else if (c == cmdBack) goBack();
                else if (c == cmdOpen) {
                    if (hitboxes.size() > 0 && focusedIndex >= 0 && focusedIndex < hitboxes.size()) {
                        ClickableArea box = (ClickableArea) hitboxes.elementAt(focusedIndex);
                        processCanvasClickUrl(box.action);
                    }
                }
            }
        });
    }

    public void refreshConfiguration() {
        font = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, RetroReddit.fontSize);
        fontSmall = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL);
        fontBold = Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, RetroReddit.fontSize);
        if (RetroReddit.themeColor == 0) { 
            colorBg = 0xFFFFFF; colorFg = 0x000000; colorLink = 0x000000; colorMeta = 0x555555; colorLine = 0xCCCCCC;
        } else if (RetroReddit.themeColor == 1) { 
            colorBg = 0x000000; colorFg = 0xFFFFFF; colorLink = 0xFFFFFF; colorMeta = 0xAAAAAA; colorLine = 0x333333;
        } else { 
            colorBg = 0x000033; colorFg = 0xFFFFFF; colorLink = 0xFFFFFF; colorMeta = 0xCCCCCC; colorLine = 0x111155;
        }
        colorFocus = 0xFF0000; 
        repaint();
    }

    public void loadPage(String url, String title, int state, int page) {
        this.currentUrl = cleanUrl(url);
        this.headerTitle = title;
        this.currentState = state;
        this.currentPage = page;
        this.parsedItemCount = 0;
        this.scrollY = 0; this.focusedIndex = 0;
        this.elements.removeAllElements();
        this.statusState = "Loading page " + (page + 1) + "...";
        repaint();
        new Thread(this).start();
    }

    private void goBack() {
        if (currentState != STATE_FEED) midlet.openPage("http://www.retroreddit.com/r/popular", "POPULAR", STATE_FEED, 0);
    }

    public static String cleanUrl(String url) {
        if (url == null) return "";
        url = replaceString(url, "retroreddit.com//r/", "retroreddit.com/r/");
        if (!url.startsWith("http")) {
            if (url.startsWith("/")) url = "http://www.retroreddit.com" + url;
            else url = "http://www.retroreddit.com/" + url;
        }
        return url;
    }

    public void run() {
        HttpConnection hc = null;
        InputStream is = null;
        try {
            hc = (HttpConnection) Connector.open(currentUrl);
            hc.setRequestMethod(HttpConnection.GET);
            
            if (hc.getResponseCode() == HttpConnection.HTTP_OK) {
                is = hc.openInputStream();
                statusState = "Reading data...";
                repaint();
                
                StringBuffer sb = new StringBuffer();
                int ch; int loopCounter = 0; int imgCount = 0;
                
                while ((ch = is.read()) != -1) {
                    sb.append((char) ch);
                    if (ch == '\n') {
                        String lineStr = sb.toString();
                        sb.setLength(0);
                        loopCounter++;
                        
                        if (loopCounter % 15 == 0) { try { Thread.sleep(2); } catch (Exception ex) {} }
                        
                        String upperLine = lineStr.toUpperCase();
                        if (upperLine.indexOf("<FORM") != -1 || upperLine.indexOf("<TEXTAREA") != -1 || upperLine.indexOf("<NAV") != -1) continue;

                        if (RetroReddit.showImages && lineStr.indexOf("<img") != -1 && lineStr.indexOf("src=\"") != -1) {
                            String imgSrc = extractAttribute(lineStr, "src=\"", "\"");
                            if (imgSrc.length() > 0) {
                                imgCount++;
                                parsedItemCount++;
                                if (parsedItemCount > currentPage * ITEMS_PER_PAGE && parsedItemCount <= (currentPage + 1) * ITEMS_PER_PAGE) {
                                    if (!imgSrc.startsWith("http")) {
                                        if (imgSrc.startsWith("/")) imgSrc = "http://www.retroreddit.com" + imgSrc;
                                        else imgSrc = "http://www.retroreddit.com/" + imgSrc;
                                    }
                                    String proxyUrl = imgSrc;
                                    if (imgSrc.indexOf("image.php") == -1) {
                                        proxyUrl = "http://www.retroreddit.com/image.php?url=" + imgSrc + "&size=" + RetroReddit.imageScale;
                                    }
                                    Image scaledImg = downloadAndScaleImage(proxyUrl, RetroReddit.imageScale);
                                    if (scaledImg != null) elements.addElement(new ImageRecord(scaledImg));
                                }
                            }
                        }
                        
                        parseCanvasLine(lineStr);
                        
                        if (parsedItemCount > (currentPage + 1) * ITEMS_PER_PAGE) break;
                    }
                }
                if (sb.length() > 0) parseCanvasLine(sb.toString());
                
                if (currentPage > 0) elements.insertElementAt(new FeedLink("<- Previous Page", "", "LOCAL_PAGE:" + (currentPage - 1)), 0);
                if (parsedItemCount > (currentPage + 1) * ITEMS_PER_PAGE) elements.addElement(new FeedLink("Next Page ->", "Load next part of the post", "LOCAL_PAGE:" + (currentPage + 1)));

                if (elements.isEmpty()) elements.addElement("No readable data found.");
                statusState = null;
            } else statusState = "HTTP Error: " + hc.getResponseCode();
        } catch (Exception e) {
            statusState = "Network error.";
        } finally {
            try { if (is != null) is.close(); } catch (Exception e) {}
            try { if (hc != null) hc.close(); } catch (Exception e) {}
            repaint();
        }
    }

    private void parseCanvasLine(String line) {
        line = line.trim();
        if (line.length() == 0 || line.indexOf("<script") != -1 || line.indexOf("<style") != -1) return;
        
        String upperLine = line.toUpperCase();
        if (upperLine.indexOf("ASKREDDIT") != -1 && upperLine.indexOf("MOVIES") != -1 && upperLine.indexOf("GAMING") != -1) return;

        if (currentState == STATE_FEED) {
            if (line.indexOf("<a href=") != -1 && line.indexOf("</a>") != -1) {
                String href = extractAttribute(line, "href=\"", "\"");
                String text = stripHTML(line);
                if (text.length() > 2 && href.length() > 1 && !href.equals("/") && !isIgnoredMenuText(text, href)) {
                    parsedItemCount++;
                    if (parsedItemCount > currentPage * ITEMS_PER_PAGE && parsedItemCount <= (currentPage + 1) * ITEMS_PER_PAGE) {
                        elements.addElement(new FeedLink(text, "", href));
                    }
                }
            } else {
                String cleanMeta = stripHTML(line);
                String lower = cleanMeta.toLowerCase();
                if (cleanMeta.length() > 0 && cleanMeta.length() < 80 && !isIgnoredMenuText(cleanMeta, "")) {
                    if (lower.indexOf("point") != -1 || lower.indexOf("vote") != -1 || lower.indexOf("comment") != -1 || lower.indexOf("by ") != -1 || lower.indexOf("ago") != -1) {
                        if (parsedItemCount > currentPage * ITEMS_PER_PAGE && parsedItemCount <= (currentPage + 1) * ITEMS_PER_PAGE) {
                            if (elements.size() > 0 && elements.lastElement() instanceof FeedLink) {
                                FeedLink lastItem = (FeedLink) elements.lastElement();
                                if (lastItem.meta.equals("")) lastItem.meta = cleanMeta;
                                else if (lastItem.meta.length() < 100) lastItem.meta += " | " + cleanMeta;
                            }
                        }
                    }
                }
            }
        } else if (currentState == STATE_THREAD || currentState == STATE_USER) {
            boolean hasLink = (line.indexOf("<a href=") != -1 && line.indexOf("</a>") != -1);
            if (hasLink) {
                String href = extractAttribute(line, "href=\"", "\"");
                String text = stripHTML(line);
                if (text.length() > 0 && !isIgnoredMenuText(text, href)) {
                    parsedItemCount++;
                    if (parsedItemCount > currentPage * ITEMS_PER_PAGE && parsedItemCount <= (currentPage + 1) * ITEMS_PER_PAGE) {
                        elements.addElement(new FeedLink(text, "[Link/User]", href));
                        elements.addElement("-----");
                    }
                }
            } else {
                String text = stripHTML(line);
                if (text.length() > 0 && !isIgnoredMenuText(text, "")) {
                    parsedItemCount++;
                    if (parsedItemCount > currentPage * ITEMS_PER_PAGE && parsedItemCount <= (currentPage + 1) * ITEMS_PER_PAGE) {
                        elements.addElement(text);
                        elements.addElement("-----"); // Separator for threads
                    }
                }
            }
        }
    }

    public static boolean isIgnoredMenuText(String text, String url) {
        String t = text.trim().toLowerCase();
        String u = url.trim().toLowerCase();

        if (t.length() == 0 || t.equals("-") || t.equals("|") || t.equals("~") || t.equals("•")) return true;
        if (t.equals("share") || t.equals("save") || t.equals("hide") || t.equals("report") || t.equals("award")) return true;
        
        if (u.indexOf("/comments/") != -1) return false;
        if (t.indexOf("askreddit") != -1 && t.indexOf("movies") != -1) return true;

        String soloLetras = "";
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c >= 'a' && c <= 'z') soloLetras += c;
        }

        String[] menuWords = {"all", "askreddit", "movies", "gaming", "worldnews", "news", 
                              "todayilearned", "programming", "vintagecomputing", "retrobattlestations",
                              "top", "new", "hot", "rising", "controversial"};
        for (int i = 0; i < menuWords.length; i++) {
            if (soloLetras.equals(menuWords[i])) return true;
        }

        if (soloLetras.equals("home") || soloLetras.equals("popular") || soloLetras.equals("retroreddit") ||
            soloLetras.equals("search") || soloLetras.equals("login") || soloLetras.equals("register") ||
            t.indexOf("submit a new") != -1 || t.indexOf("view more") != -1) {
            return true;
        }

        return false;
    }

    public static String extractAttribute(String source, String startToken, String endToken) {
        int start = source.indexOf(startToken);
        if (start == -1) return "";
        start += startToken.length();
        int end = source.indexOf(endToken, start);
        if (end == -1) end = source.length();
        return source.substring(start, end);
    }
    
    public static String stripHTML(String html) {
        StringBuffer sb = new StringBuffer();
        boolean inTag = false;
        String lowerHtml = html.toLowerCase();
        
        for (int i = 0; i < html.length(); i++) {
            char c = html.charAt(i);
            if (c == '<') {
                inTag = true;
                if (lowerHtml.startsWith("<br", i) || lowerHtml.startsWith("<p", i) || lowerHtml.startsWith("<div", i) || lowerHtml.startsWith("<li", i)) {
                    if (sb.length() > 0 && sb.charAt(sb.length() - 1) != ' ' && sb.charAt(sb.length() - 1) != '\n') {
                        sb.append(' ');
                    }
                }
            } else if (c == '>') {
                inTag = false;
            } else if (!inTag) {
                // Formatting improvement: Spacing after periods before capitals to avoid glued words
                if (c == '.' && i + 1 < html.length() && html.charAt(i+1) >= 'A' && html.charAt(i+1) <= 'Z') {
                    sb.append(". ");
                } else {
                    sb.append(c);
                }
            }
        }
        
        String clean = sb.toString();
        clean = replaceString(clean, "&amp;", "&");
        clean = replaceString(clean, "&quot;", "\"");
        clean = replaceString(clean, "&gt;", ">");
        clean = replaceString(clean, "&lt;", "<");
        return replaceString(clean, "&#39;", "'").trim();
    }

    public static String replaceString(String original, String target, String replacement) {
        int i = original.indexOf(target);
        if (i == -1) return original;
        return original.substring(0, i) + replacement + replaceString(original.substring(i + target.length()), target, replacement);
    }

    public static Image downloadAndScaleImage(String url, int targetSize) {
        HttpConnection hc = null;
        InputStream is = null;
        try {
            hc = (HttpConnection) Connector.open(url);
            is = hc.openInputStream();
            Image raw = Image.createImage(is);
            
            int srcW = raw.getWidth(); int srcH = raw.getHeight();
            if (srcW <= targetSize && srcH <= targetSize) return raw;
            
            int destW = targetSize;
            int destH = (srcH * targetSize) / srcW;
            if (destH > targetSize) { destH = targetSize;
            destW = (srcW * targetSize) / srcH; }
            
            int[] srcPixels = new int[srcW * srcH];
            raw.getRGB(srcPixels, 0, srcW, 0, 0, srcW, srcH);
            int[] destPixels = new int[destW * destH];
            int xRatio = (srcW << 16) / destW;
            int yRatio = (srcH << 16) / destH;
            for (int i = 0; i < destH; i++) {
                int y2 = ((i * yRatio) >> 16);
                for (int j = 0; j < destW; j++) {
                    int x2 = ((j * xRatio) >> 16);
                    destPixels[(i * destW) + j] = srcPixels[(y2 * srcW) + x2];
                }
            }
            return Image.createRGBImage(destPixels, destW, destH, true);
        } catch (Throwable t) { 
            return null;
        } finally {
            try { if (is != null) is.close(); } catch (Exception e) {}
            try { if (hc != null) hc.close(); } catch (Exception e) {}
        }
    }

    protected void paint(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        hitboxes.removeAllElements();
        int contentY = 0;
        
        for (int i = 0; i < elements.size(); i++) {
            int itemHeight = 0;
            Object el = elements.elementAt(i);
            
            if (el instanceof FeedLink) {
                FeedLink item = (FeedLink) el;
                String[] tLines = splitTextIntoLines(item.title, fontBold, w - 10);
                String[] mLines = splitTextIntoLines(item.meta, fontSmall, w - 10);
                itemHeight = (tLines.length * (fontBold.getHeight() + 2)) + (mLines.length * (fontSmall.getHeight() + 2)) + 10;
                hitboxes.addElement(new ClickableArea(4, contentY, w - 8, itemHeight, item.url));
            } else if (el instanceof ImageRecord) {
                itemHeight = ((ImageRecord)el).img.getHeight() + 10; 
                hitboxes.addElement(new ClickableArea(4, contentY, w - 8, itemHeight, ""));
            } else {
                String text = (String) el; 
                Font activeFont = font;
                if (currentState == STATE_THREAD || currentState == STATE_USER) {
                    if (!text.equals("-----")) activeFont = fontBold;
                }
                String[] lines = splitTextIntoLines(text, activeFont, w - 10);
                itemHeight = (lines.length * (activeFont.getHeight() + 2)) + 8;
                hitboxes.addElement(new ClickableArea(4, contentY, w - 8, itemHeight, "")); 
            }
            contentY += itemHeight;
        }

        int headerHeight = 2 + fontBold.getHeight() + 6;
        int clipY = headerHeight;
        maxScroll = contentY - (h - clipY);
        if (maxScroll < 0) maxScroll = 0;
        if (hitboxes.size() > 0 && isKeyboardAction) {
            if (focusedIndex >= hitboxes.size()) focusedIndex = hitboxes.size() - 1;
            if (focusedIndex < 0) focusedIndex = 0;
            ClickableArea fb = (ClickableArea) hitboxes.elementAt(focusedIndex);
            int focusScreenY = clipY + fb.y - scrollY;
            if (focusScreenY < clipY) scrollY = fb.y; 
            else if (focusScreenY + fb.h > h) scrollY = fb.y + fb.h - (h - clipY);
            isKeyboardAction = false;
        }
        
        if (scrollY < 0) scrollY = 0;
        if (scrollY > maxScroll) scrollY = maxScroll;

        g.setColor(colorBg); g.fillRect(0, 0, w, h);

        int currentY = 2;
        g.setFont(fontBold);
        g.setColor(0x00A88F);
        g.drawString("Retro", 4, currentY, Graphics.TOP | Graphics.LEFT);
        int rw = fontBold.stringWidth("Retro ");
        g.setColor(0xFF66B2); g.drawString("reddit", 4 + rw, currentY, Graphics.TOP | Graphics.LEFT);
        g.setFont(fontSmall); g.setColor(colorFg);
        g.drawString(headerTitle, 4 + rw + fontBold.stringWidth("reddit "), currentY + 2, Graphics.TOP | Graphics.LEFT);
        
        currentY += fontBold.getHeight() + 4;
        g.setColor(colorLine); g.drawLine(0, currentY, w, currentY);

        g.setClip(0, clipY, w, h - clipY);
        if (statusState != null) {
            g.setFont(font); g.setColor(colorFg);
            g.drawString(statusState, w / 2, clipY + 30, Graphics.HCENTER | Graphics.TOP);
        } else {
            for (int i = 0; i < elements.size(); i++) {
                ClickableArea box = (ClickableArea) hitboxes.elementAt(i);
                int screenY = clipY + box.y - scrollY;
                
                if (screenY + box.h > clipY && screenY < h) {
                    int drawY = screenY;
                    Object el = elements.elementAt(i);
                    
                    if (el instanceof FeedLink) {
                        FeedLink item = (FeedLink) el;
                        String[] tLines = splitTextIntoLines(item.title, fontBold, w - 10);
                        String[] mLines = splitTextIntoLines(item.meta, fontSmall, w - 10);
                        
                        g.setFont(fontBold); g.setColor(colorLink);
                        for (int j = 0; j < tLines.length; j++) {
                            g.drawString(tLines[j], 5, drawY, Graphics.TOP | Graphics.LEFT);
                            drawY += fontBold.getHeight() + 2;
                        }
                        
                        g.setFont(fontSmall);
                        g.setColor(colorMeta);
                        for (int j = 0; j < mLines.length; j++) {
                            g.drawString(mLines[j], 5, drawY, Graphics.TOP | Graphics.LEFT);
                            drawY += fontSmall.getHeight() + 2;
                        }
                        drawY += 4;
                        g.setColor(colorLine); g.drawLine(10, drawY, w - 10, drawY);
                        
                    } else if (el instanceof ImageRecord) {
                        ImageRecord ir = (ImageRecord) el;
                        g.setColor(colorLine);
                        int imgX = w / 2 - ir.img.getWidth() / 2;
                        g.drawRect(imgX - 2, drawY + 2, ir.img.getWidth() + 4, ir.img.getHeight() + 4);
                        g.drawImage(ir.img, imgX, drawY + 4, Graphics.TOP | Graphics.LEFT);
                    } else {
                        String text = (String) el;
                        Font activeFont = font;
                        if (currentState == STATE_THREAD || currentState == STATE_USER) {
                            if (!text.equals("-----")) activeFont = fontBold;
                        }
                        String[] lines = splitTextIntoLines(text, activeFont, w - 10);
                        g.setFont(activeFont);
                        if(text.indexOf("-----") != -1 || text.indexOf("--- Content limited") != -1) g.setColor(colorMeta);
                        else g.setColor(colorFg);
                        
                        for (int j = 0; j < lines.length; j++) {
                            g.drawString(lines[j], 5, drawY, Graphics.TOP | Graphics.LEFT);
                            drawY += activeFont.getHeight() + 2;
                        }
                        drawY += 2;
                        if (currentState == STATE_FEED) {
                            g.setColor(colorLine); g.drawLine(10, drawY, w - 10, drawY);
                        }
                    }
                }
            }
        }
        g.setClip(0, 0, w, h);
        if (hitboxes.size() > 0 && currentState == STATE_FEED && statusState == null) {
            ClickableArea fb = (ClickableArea) hitboxes.elementAt(focusedIndex);
            int focusScreenY = clipY + fb.y - scrollY;
            g.setColor(colorFocus);
            g.drawRect(fb.x - 2, focusScreenY - 2, fb.w + 4, fb.h + 2);
        }
    }

    protected void keyPressed(int keyCode) {
        int action = getGameAction(keyCode);
        if (action == UP || keyCode == KEY_NUM2) { focusedIndex--; isKeyboardAction = true; } 
        else if (action == DOWN || keyCode == KEY_NUM8) { focusedIndex++; isKeyboardAction = true; } 
        else if (action == FIRE || keyCode == KEY_NUM5) {
            if (hitboxes.size() > 0 && focusedIndex >= 0 && focusedIndex < hitboxes.size()) {
                ClickableArea box = (ClickableArea) hitboxes.elementAt(focusedIndex);
                processCanvasClickUrl(box.action);
            }
        }
        repaint();
    }

    protected void pointerPressed(int x, int y) { lastTouchY = y; isDragMode = false; }
    protected void pointerDragged(int x, int y) {
        int deltaY = lastTouchY - y;
        if (Math.abs(deltaY) > 5) { scrollY += deltaY; lastTouchY = y; isDragMode = true; repaint(); }
    }
    protected void pointerReleased(int x, int y) {
        if (!isDragMode) {
            int clipY = 2 + fontBold.getHeight() + 6;
            for (int i = hitboxes.size() - 1; i >= 0; i--) {
                ClickableArea box = (ClickableArea) hitboxes.elementAt(i);
                int screenY = clipY + box.y - scrollY;
                if (x >= box.x && x <= (box.x + box.w) && y >= screenY && y <= (screenY + box.h)) {
                    focusedIndex = i;
                    processCanvasClickUrl(box.action); break;
                }
            }
        }
    }

    private void processCanvasClickUrl(String url) {
        if (url == null || url.length() == 0) return;
        if (url.startsWith("LOCAL_PAGE:")) {
            int nextPage = Integer.parseInt(url.substring(11));
            midlet.openPage(currentUrl, headerTitle, currentState, nextPage);
        } else {
            midlet.processGlobalClickUrl(url);
        }
    }

    private String[] splitTextIntoLines(String text, Font f, int maxW) {
        if(maxW <= 0) maxW = 100;
        Vector lines = new Vector(); StringBuffer cur = new StringBuffer(); int sIdx = 0;
        while ((sIdx = text.indexOf(' ')) != -1) {
            String w = text.substring(0, sIdx + 1);
            if (f.stringWidth(cur.toString() + w) > maxW) {
                if (cur.length() > 0) lines.addElement(cur.toString().trim());
                cur = new StringBuffer(w);
            } else cur.append(w);
            text = text.substring(sIdx + 1);
        }
        cur.append(text); lines.addElement(cur.toString().trim());
        String[] out = new String[lines.size()]; lines.copyInto(out); return out;
    }
}

// --- SHARED CLASSES ---
class ClickableArea {
    int x, y, w, h; String action; 
    public ClickableArea(int x, int y, int w, int h, String a) { this.x = x; this.y = y; this.w = w; this.h = h; this.action = a; }
}

class FeedLink {
    String title, meta, url;
    public FeedLink(String t, String m, String u) { this.title = t; this.meta = m; this.url = u; }
}

class ImageRecord {
    Image img;
    public ImageRecord(Image img) { this.img = img; }
}