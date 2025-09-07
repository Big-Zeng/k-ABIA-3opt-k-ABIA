# Fusion of k-means and Local Search Approach: An Improved Angular Bisector Insertion Algorithm for TSP

This repository contains the implementation code for the research paper:  
**"Fusion of k-means and Local Search Approach: An Improved Angular Bisector Insertion Algorithm for Solving the Traveling Salesman Problem"**
this link: https://www.mdpi.com/2073-8994/17/8/1345  
## How to Run

The entry point for executing the algorithm is located in the following class:  
`com.test.service.ExperimentalVersion2`

## Datasets

This implementation uses datasets from **TSPLIB** (Traveling Salesman Problem Library), a standard collection of TSP benchmark instances.

To use the datasets:
1. Locate the `map` variable in the `ExperimentalVersion2` class
2. Remove the comment markers (uncomment) to enable dataset loading

## About the Paper

This research proposes an improved version of the Angular Bisector Insertion Algorithm (ABIA) for solving the Traveling Salesman Problem (TSP). By integrating k-means clustering with the 3-opt local search strategy, the study develops two novel approaches:
- k-ABIA-3opt (combining k-means, ABIA, and 3-opt)
- k-ABIA (integrating k-means with ABIA)


## Contact

For questions related to the code or the research, you can:
- Open an issue or submit a pull request in this GitHub repository.
- Contact the paper's authors directly via their respective academic or professional channels.

We welcome feedback and discussions to improve the implementation or address any issues.
