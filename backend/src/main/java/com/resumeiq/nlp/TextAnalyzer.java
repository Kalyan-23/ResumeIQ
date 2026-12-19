package com.resumeiq.nlp;
import java.util.*; import java.util.regex.*; import java.util.stream.*;
public final class TextAnalyzer {
 private TextAnalyzer(){} private static final Map<String,String> SYNONYMS=Map.of("js","javascript","nodejs","node.js","postgres","postgresql","ml","machine learning","ai","artificial intelligence");
 private static final Set<String> STOP=Set.of("the","and","for","with","from","that","this","are","was","have","has","your","our","into","using","years","year","work","experience");
 private static List<String> terms(String text) {
  return Arrays.stream(Objects.toString(text,"").toLowerCase(Locale.ROOT)
    .replaceAll("[^a-z0-9+#.]", " ").split("\\s+"))
    .map(t->t.replaceAll("^\\.+|\\.+$", ""))
    .filter(t->t.length()>1&&!STOP.contains(t)).map(t->SYNONYMS.getOrDefault(t,t)).toList();
 }
 public static Set<String> tokens(String text){return new LinkedHashSet<>(terms(text));}
 public static Set<String> skills(String text){
  Set<String> found=new TreeSet<>();String lower=Objects.toString(text,"").toLowerCase(Locale.ROOT);
  for(String s:SkillDictionary.ALL)if(hasSkill(lower,s))found.add(s);
  for(var alias:SYNONYMS.entrySet())if(SkillDictionary.ALL.contains(alias.getValue())&&hasSkill(lower,alias.getKey()))found.add(alias.getValue());
  return found;
 }
 private static boolean hasSkill(String text,String skill){
  return Pattern.compile("(?<![a-z0-9_+#])"+Pattern.quote(skill)+"(?![a-z0-9_+#])").matcher(text).find();
 }
 public static double cosine(String a,String b){
  Map<String,Integer> av=frequency(terms(a)),bv=frequency(terms(b));
  double dot=0,an=0,bn=0;
  for(var e:av.entrySet()){double n=e.getValue();an+=n*n;dot+=n*bv.getOrDefault(e.getKey(),0);}
  for(int v:bv.values())bn+=(double)v*v;
  return an==0||bn==0?0:dot/Math.sqrt(an*bn);
 }
 private static Map<String,Integer> frequency(List<String> words){Map<String,Integer> m=new HashMap<>();words.forEach(w->m.merge(w,1,Integer::sum));return m;}
 public static final class SkillDictionary { public static final Set<String> ALL=Set.of("java","spring boot","spring","javascript","typescript","react","angular","sql","mysql","postgresql","mongodb","python","machine learning","data analysis","tableau","power bi","aws","docker","kubernetes","git","rest","hibernate","jpa","html","css","node.js","excel","statistics","tensorflow","pytorch","artificial intelligence","c++","c#"); }
}
