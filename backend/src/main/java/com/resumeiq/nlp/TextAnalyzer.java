package com.resumeiq.nlp;
import java.util.*; import java.util.regex.*; import java.util.stream.*;
public final class TextAnalyzer {
 private TextAnalyzer(){} private static final Map<String,String> SYNONYMS=Map.of("js","javascript","nodejs","node.js","postgres","postgresql","ml","machine learning","ai","artificial intelligence");
 private static final Set<String> STOP=Set.of("the","and","for","with","from","that","this","are","was","have","has","your","our","into","using","years","year","work","experience");
 public static Set<String> tokens(String text){return Arrays.stream(text.toLowerCase().replaceAll("[^a-z0-9+#.]"," ").split("\\s+")).filter(t->t.length()>1&&!STOP.contains(t)).map(t->SYNONYMS.getOrDefault(t,t)).collect(Collectors.toCollection(LinkedHashSet::new));}
 public static Set<String> skills(String text){ Set<String> found=new TreeSet<>(); String lower=" "+text.toLowerCase()+" "; for(String s: SkillDictionary.ALL) if(lower.contains(s)) found.add(s); return found; }
 public static double cosine(String a,String b){ Map<String,Integer> av=frequency(tokens(a)),bv=frequency(tokens(b)); Set<String> vocab=new HashSet<>(av.keySet());vocab.addAll(bv.keySet());double dot=0,an=0,bn=0;for(String t:vocab){double x=av.getOrDefault(t,0),y=bv.getOrDefault(t,0);dot+=x*y;an+=x*x;bn+=y*y;}return an==0||bn==0?0:dot/Math.sqrt(an*bn); }
 private static Map<String,Integer> frequency(Set<String> words){Map<String,Integer> m=new HashMap<>();words.forEach(w->m.merge(w,1,Integer::sum));return m;}
 public static final class SkillDictionary { public static final Set<String> ALL=Set.of("java","spring boot","spring","javascript","typescript","react","angular","sql","mysql","postgresql","mongodb","python","machine learning","data analysis","tableau","power bi","aws","docker","kubernetes","git","rest","hibernate","jpa","html","css","node.js","excel","statistics","tensorflow","pytorch","c++","c#"); }
}
