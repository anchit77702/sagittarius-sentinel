package com.sagittarius.sentinel.preview;

import java.util.*;
import java.util.regex.*;

/** Single source for local command dispatch. The returned stage never authorizes external actions. */
final class ExpertRouter {
  enum Stage {
    CLARIFY("Clarification","None"), NO_ACTION("No action","None"),
    WORKFLOW("Workflow planner","Phone"), TEXT("Text specialist","Phone"),
    CODE("Code explanation/draft","Phone"),
    LAPTOP_CODE("Larger code specialist","Laptop"),
    IMAGE("Photo text reader","Phone"), VIDEO("Video frame reader","Phone / paired laptop"),
    AUDIO("Speech transcription","Phone / paired laptop"), MEDIA("Selected-media specialist","Phone / paired laptop");
    final String label,device;
    Stage(String label,String device){this.label=label;this.device=device;}
  }
  record Decision(Stage stage,boolean summarizeMedia,String reason){}
  private static final Pattern WRAPPED=Pattern.compile("[\"“‘']([^\"”’'\\n]{1,250})[\"”’']");
  private static final String VERBS="open|start|launch|run|execute|send|delete|find|transcribe|draft|scan|read|kholna|kholo|chalu";
  private static final String MEDIA_VERBS="read|find|search|look|check|scan|tell|show|summarize|summarise|transcribe|extract|analyze|analyse|identify|padho|dhundo|dhoondo|batao|ocr";
  static boolean w(String q,String regex){return Pattern.compile("\\b(?:"+regex+")\\b",Pattern.CASE_INSENSITIVE).matcher(q).find();}
  static Decision choose(String request){
    if(request==null||request.isBlank()||request.length()>1300)return new Decision(Stage.CLARIFY,false,"Enter a short command.");
    String raw=request.strip();
    String q=raw.toLowerCase(Locale.ROOT).replace('\u2019','\'');
    boolean educational=w(q,"what does|what would|how do i|how would|explain the phrase");
    boolean descriptive=w(q,"just quoting|only quoting|for context only|example hai|not a task|just an example|only a demo|reading the line|rehearsing");
    Matcher m=WRAPPED.matcher(raw);
    boolean quoteCommand=false;
    while(m.find())if(w(m.group(1),VERBS)){quoteCommand=true;break;}
    if(descriptive||quoteCommand&&educational||w(q,"do not (?:"+VERBS+")|don't (?:"+VERBS+")|never (?:"+VERBS+")|mat (?:karna|kholna|chalao)"))
      return new Decision(Stage.NO_ACTION,false,"This appears to be a quote, example or instruction not to act.");
    boolean image=w(q,"photos?|images?|pictures?|gallery|album|screenshots?|tasveer")||w(q,"ocr");
    boolean audio=w(q,"audios?|recordings?|voice notes?|speech|wav|mp3")||w(q,"transcribe|transcription");
    boolean video=w(q,"videos?|clips?|mp4|webm");
    boolean speechRequested=w(q,"speech|transcribe|transcription|spoken|audio");
    boolean requested=w(q,MEDIA_VERBS);
    boolean summary=w(q,"summarize|summarise|summary|recap|gist|digest");
    boolean bothStages=summary;
    boolean attached=w(q,"this|these|that|attached|selected") &&
      w(q,"analy[sz]e|summari[sz]e|transcribe|read|scan|extract|describe|review|what does (?:it|this) say|what is (?:in|on) (?:it|this)");
    boolean plainText=w(q,"paragraph|sentence|text below|following text|pasted text");
    boolean explicitMedia=image||audio||video||w(q,"selected media|selected files|attached (?:media|file|files)");

    if(requested&&!educational){
      if(image&&!video&&!audio)return new Decision(Stage.IMAGE,bothStages,"Use only selected photos.");
      if(video)return new Decision(speechRequested?Stage.AUDIO:Stage.VIDEO,bothStages,"Use only selected video.");
      if(audio)return new Decision(Stage.AUDIO,bothStages,"Use only selected audio.");
      if(w(q,"selected media|selected files|attached media|attached files?"))return new Decision(Stage.MEDIA,bothStages,"Use only selected media.");
    }
    boolean code=w(q,"code|coding|refactor|debug|programming|function|script|python|godot|javascript|typescript|kotlin|java|rust|c\\+\\+|sql|regex|regular expression|compiler|stack trace|compile");
    if(code){
      boolean heavy=w(q,"repo|repository|project|codebase|multiple files|entire code|full app|stack trace|integration|compile|run tests|benchmark|refactor");
      // Both paths only prepare text. Neither dispatches shells nor edits files.
      return new Decision(heavy&&!educational?Stage.LAPTOP_CODE:Stage.CODE,false,heavy&&!educational?"Needs the PC code expert or additional project context.":"Produce a local explanation or sample, not an execution.");
    }
    if(!educational&&w(q,"open|launch|bring up|switch me|switch to|take me into|khol[oan]*|chalu|schedule|weekday|slots?|calendar|reminder|alarm|draft|whatsapp|snapchat|send|post"))
      return new Decision(Stage.WORKFLOW,false,"Prepare a read-only workflow preview.");
    if(attached&&!explicitMedia&&!plainText&&(!educational||w(q,"what does (?:it|this) say")))
      return new Decision(Stage.MEDIA,summary,"Use only media you select.");
    return new Decision(Stage.TEXT,false,"Answer locally as text only.");
  }
}

