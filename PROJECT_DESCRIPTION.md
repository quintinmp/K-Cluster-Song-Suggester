




## Motivation

Your previous project was to use K-Means clustering to recommend songs to users based on how similar they were to another user. Next you will find how influential a user was in this process and output the users in order of how much they affected recommendations to other users.

## Task

You will enhance the program to calculate and display the influence of each user in shaping the recommendation clusters. The program should:
1. Calculate the influence score for each user based on their interactions and similarities with other users.
2. Modify the clustering process to include these influence scores in determining song clusters.
3. Output a report showing the top influential users in order of their influence and their impact on the song clusters.

Here’s a pseudo-code outline for the new functionality:

```
For each user U in the dataset:
Calculate influence_score based on interactions and similarity scores with other users
For each song cluster K influenced by user U:
Adjust cluster properties based on influence_score
Generate report listing top users and their influence scores and output to file
```

## How to check code

Run the code with the following command:
```
gradle run -q --args="'input_files/songFileName' 'input_files/ratingsFileName' 'output_files/influenceOut' K N

```
This will use the same command from PA6/7 and cluster numbers but will have a different output